package moe.misakachan.chapssalddeok.data

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import moe.misakachan.chapssalddeok.data.interview.RemoteInterviewRepository
import moe.misakachan.chapssalddeok.data.phone.RemotePhoneScheduleRepository
import moe.misakachan.chapssalddeok.data.remote.InterviewSocketClient
import moe.misakachan.chapssalddeok.data.remote.ServerApi
import moe.misakachan.chapssalddeok.data.report.RemoteReportRepository
import moe.misakachan.chapssalddeok.data.resume.RemoteResumeRepository
import moe.misakachan.chapssalddeok.data.user.RemoteUserRepository
import moe.misakachan.chapssalddeok.domain.error.AppError
import moe.misakachan.chapssalddeok.domain.interview.InterviewMode
import moe.misakachan.chapssalddeok.domain.interview.InterviewOptions
import moe.misakachan.chapssalddeok.domain.interview.SessionStatus
import moe.misakachan.chapssalddeok.domain.phone.ScheduleStatus
import moe.misakachan.chapssalddeok.domain.report.Verdict
import moe.misakachan.chapssalddeok.domain.user.ProfileUpdate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class RepositoriesTest {
    private fun socket() = InterviewSocketClient(HttpClient(MockEngine { error("no websocket in tests") }), "https://example.test", { "tok" })

    private val resumeJson = """{"id":"r1","fileName":"cv.pdf","textLength":10,"createdAt":"2026-05-01T10:00:00Z","jobRole":"백엔드"}"""

    @Test
    fun `user update sends only the given fields`() = runTest {
        val server = MockServer { json("""{"id":"u1","displayName":"새 이름","jobRole":"백엔드"}""") }
        val profile = RemoteUserRepository(server.api).updateProfile(ProfileUpdate(displayName = "새 이름", jobRole = "백엔드")).getOrThrow()
        assertEquals("새 이름", profile.displayName)
        assertEquals(HttpMethod.Patch, server.requests.single().method)
        val body = server.bodyOf()
        assertTrue(body, "careerLevel" !in body && "email" !in body)
        assertTrue(body, "\"displayName\":\"새 이름\"" in body)
    }

    @Test
    fun `resume list and delete`() = runTest {
        val server = MockServer { request ->
            if (request.method == HttpMethod.Delete) respond("", HttpStatusCode.NoContent) else json("[$resumeJson]")
        }
        val repo = RemoteResumeRepository(server.api)
        val list = repo.list().getOrThrow()
        assertEquals("백엔드", list.single().jobRole)
        assertEquals(Instant.parse("2026-05-01T10:00:00Z"), list.single().createdAt)
        assertTrue(repo.delete("r1").isSuccess)
        assertEquals("https://example.test/api/v1/resumes/r1", server.requests.last().url.toString())
    }

    @Test
    fun `resume limit becomes an AppError with a korean message`() = runTest {
        val server = MockServer { apiError(HttpStatusCode.Conflict, "resume_limit_reached") }
        val error = RemoteResumeRepository(server.api).upload("cv.pdf", byteArrayOf(1, 2, 3)).exceptionOrNull() as AppError
        assertEquals(AppError.Kind.LIMIT, error.kind)
        assertEquals("resume_limit_reached", error.code)
        assertTrue(error.message.contains("이력서"))
    }

    @Test
    fun `resume job role clear sends an empty value`() = runTest {
        val server = MockServer { json(resumeJson) }
        RemoteResumeRepository(server.api).updateJobRole("r1", null).getOrThrow()
        assertEquals("""{"jobRole":""}""", server.bodyOf())
    }

    @Test
    fun `interview create sends options and maps the session`() = runTest {
        val server = MockServer { json("""{"id":"s1","status":"created","resumeId":"r1","jobRole":"백엔드","mode":"MOCK","followUp":false}""", HttpStatusCode.Created) }
        val repo = RemoteInterviewRepository(server.api, socket())
        val session = repo.create(InterviewOptions(resumeId = "r1", questionCount = 3, followUp = false, questions = listOf("자기소개"))).getOrThrow()
        assertEquals(SessionStatus.CREATED, session.status)
        assertEquals(InterviewMode.MOCK, session.mode)
        assertEquals(false, session.followUp)
        val body = server.bodyOf()
        assertTrue(body, "\"questionCount\":3" in body && "\"followUp\":false" in body && "\"questions\":[\"자기소개\"]" in body)
        assertTrue(body, "scheduleId" !in body)
    }

    @Test
    fun `history passes the limit`() = runTest {
        val server = MockServer { json("""[{"sessionId":"s1","createdAt":"2026-05-01T10:00:00Z","mode":"MOCK","status":"finished","verdict":"FAIL","overallScore":40}]""") }
        val repo = RemoteInterviewRepository(server.api, socket())
        val items = repo.history(10).getOrThrow()
        assertEquals(Verdict.FAIL, items.single().verdict)
        assertEquals("10", server.requests.single().url.parameters["limit"])
    }

    @Test
    fun `report createOrGet posts and honors partial`() = runTest {
        val reportJson = """{"id":"r","sessionId":"s1","verdict":"PASS","verdictLabel":"찹쌀떡","overallScore":70,"createdAt":"2026-05-01T10:00:00Z"}"""
        val server = MockServer { json(reportJson) }
        val repo = RemoteReportRepository(server.api)
        assertEquals(70, repo.createOrGet("s1").getOrThrow().overallScore)
        repo.createOrGet("s1", partial = true).getOrThrow()
        assertEquals(HttpMethod.Post, server.requests[0].method)
        assertEquals(null, server.requests[0].url.parameters["partial"])
        assertEquals("true", server.requests[1].url.parameters["partial"])
    }

    @Test
    fun `missing report is a NOT_FOUND AppError`() = runTest {
        val server = MockServer { apiError(HttpStatusCode.NotFound, "report_not_found") }
        val error = RemoteReportRepository(server.api).get("s1").exceptionOrNull() as AppError
        assertEquals(AppError.Kind.NOT_FOUND, error.kind)
    }

    @Test
    fun `phone schedule create sends an ISO instant and list filters by status`() = runTest {
        val server = MockServer { request ->
            val one = """{"id":"p1","resumeId":"r1","jobRole":"백엔드","scheduledAt":"2026-06-01T01:00:00Z","status":"scheduled"}"""
            if (request.method == HttpMethod.Get) json("[$one]") else json(one, HttpStatusCode.Created)
        }
        val repo = RemotePhoneScheduleRepository(server.api)
        val at = Instant.parse("2026-06-01T01:00:00Z")
        val created = repo.create("r1", "백엔드", at).getOrThrow()
        assertEquals(at, created.scheduledAt)
        assertTrue(server.bodyOf(0), "\"scheduledAt\":\"2026-06-01T01:00:00Z\"" in server.bodyOf(0))
        repo.list(ScheduleStatus.SCHEDULED).getOrThrow()
        assertEquals("scheduled", server.requests[1].url.parameters["status"])
    }

    @Test
    fun `signed out repository call fails with NOT_SIGNED_IN`() = runTest {
        val signedOut = ServerApi(HttpClient(MockEngine { error("no request expected") }), "https://example.test", { null })
        val error = RemoteUserRepository(signedOut).me().exceptionOrNull() as AppError
        assertEquals(AppError.Kind.NOT_SIGNED_IN, error.kind)
    }
}
