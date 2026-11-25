package moe.misakachan.chapssalddeok.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ServerApiTest {
    private val json = headersOf(HttpHeaders.ContentType, "application/json")
    private val requests = mutableListOf<HttpRequestData>()

    private fun api(token: String? = "tok", handler: suspend (HttpRequestData) -> io.ktor.client.engine.mock.MockRequestHandleScope.() -> io.ktor.client.request.HttpResponseData = { error("no handler") }): ServerApi {
        val engine = MockEngine { request ->
            requests += request
            handler(request)(this)
        }
        return ServerApi(HttpClient(engine).withAppPlugins(), "https://example.test/", { token })
    }

    @Test
    fun `me sends the bearer token and parses the user`() = runTest {
        val api = api { { respond("""{"id":"u1","email":"a@b.c"}""", HttpStatusCode.OK, json) } }
        val me = api.me()
        assertEquals("u1", me.id)
        assertNull(me.displayName)
        assertEquals("Bearer tok", requests.single().headers[HttpHeaders.Authorization])
        assertEquals("https://example.test/api/v1/me", requests.single().url.toString())
    }

    @Test
    fun `server error body becomes ApiException with the code`() = runTest {
        val api = api { { respond("""{"code":"resume_limit_reached","message":"too many"}""", HttpStatusCode.Conflict, json) } }
        val e = assertThrows(ApiException::class.java) { kotlinx.coroutines.runBlocking { api.listResumes() } }
        assertEquals(409, e.status)
        assertEquals("resume_limit_reached", e.code)
    }

    @Test
    fun `non json error still maps to an ApiException`() = runTest {
        val api = api { { respondError(HttpStatusCode.BadGateway) } }
        val e = assertThrows(ApiException::class.java) { kotlinx.coroutines.runBlocking { api.me() } }
        assertEquals(502, e.status)
        assertEquals("http_502", e.code)
    }

    @Test
    fun `signed out user fails before any request is sent`() = runTest {
        val api = api(token = null)
        assertThrows(NotSignedInException::class.java) { kotlinx.coroutines.runBlocking { api.me() } }
        assertTrue(requests.isEmpty())
    }

    @Test
    fun `create interview posts json and parses the session`() = runTest {
        val api = api { { respond("""{"id":"s1","status":"CREATED","resumeId":"r1","jobRole":"백엔드","mode":"MOCK"}""", HttpStatusCode.Created, json) } }
        val session = api.createInterview(CreateInterviewRequest(resumeId = "r1", jobRole = "백엔드"))
        assertEquals("s1", session.id)
        val sent = requests.single()
        assertEquals(HttpMethod.Post, sent.method)
        val body = sent.body.toByteArray().decodeToString()
        assertTrue(body, body.contains("\"resumeId\":\"r1\"") && body.contains("\"mode\":\"MOCK\""))
    }

    @Test
    fun `report parses metrics and unknown fields are ignored`() = runTest {
        val api = api {
            {
                respond(
                    """{"id":"x","sessionId":"s1","verdict":"PASS","verdictLabel":"찹쌀떡","overallScore":77,"summary":null,
                       "strengths":["a"],"improvements":[],"contentEvaluated":true,"newField":1,
                       "metrics":{"speech_rate_spm":{"value":312.4,"unit":"spm"}},"createdAt":"2026-11-12T00:00:00Z"}""",
                    HttpStatusCode.Created, json,
                )
            }
        }
        val report = api.createReport("s1", partial = true)
        assertEquals("찹쌀떡", report.verdictLabel)
        assertEquals(312.4, report.metrics.getValue("speech_rate_spm").value, 0.0)
        assertEquals("true", requests.single().url.parameters["partial"])
    }

    @Test
    fun `delete resume accepts 204`() = runTest {
        val api = api { { respond("", HttpStatusCode.NoContent) } }
        api.deleteResume("r1")
        assertEquals(HttpMethod.Delete, requests.single().method)
    }

    @Test
    fun `update profile patches only the given fields`() = runTest {
        val api = api { { respond("""{"id":"u1","displayName":"새이름","jobRole":"백엔드","careerLevel":"신입","jobStatus":"구직중"}""", HttpStatusCode.OK, json) } }
        val user = api.updateProfile(UpdateProfileRequest(displayName = "새이름", jobRole = ""))
        assertEquals("신입", user.careerLevel)
        val sent = requests.single()
        assertEquals(HttpMethod.Patch, sent.method)
        assertEquals("https://example.test/api/v1/me", sent.url.toString())
        assertEquals("""{"displayName":"새이름","jobRole":""}""", sent.body.toByteArray().decodeToString())
    }

    @Test
    fun `upload resume sends the optional jobRole field`() = runTest {
        val api = api { { respond("""{"id":"r1","fileName":"a.pdf","textLength":3,"createdAt":"t","jobRole":"백엔드"}""", HttpStatusCode.Created, json) } }
        val r = api.uploadResume("a.pdf", byteArrayOf(1, 2, 3), jobRole = "백엔드")
        assertEquals("백엔드", r.jobRole)
        val body = requests.single().body.toByteArray().decodeToString()
        assertTrue(body, body.contains("name=jobRole") && body.contains("백엔드"))
    }

    @Test
    fun `upload resume omits jobRole when null`() = runTest {
        val api = api { { respond("""{"id":"r1","fileName":"a.pdf","textLength":3,"createdAt":"t"}""", HttpStatusCode.Created, json) } }
        api.uploadResume("a.pdf", byteArrayOf(1, 2, 3))
        val body = requests.single().body.toByteArray().decodeToString()
        assertTrue(body, !body.contains("jobRole"))
    }

    @Test
    fun `update resume job role patches and null clears with empty string`() = runTest {
        val api = api { { respond("""{"id":"r1","fileName":"a.pdf","textLength":3,"createdAt":"t"}""", HttpStatusCode.OK, json) } }
        api.updateResumeJobRole("r1", "서버")
        api.updateResumeJobRole("r1", null)
        assertEquals(HttpMethod.Patch, requests[0].method)
        assertEquals("https://example.test/api/v1/resumes/r1", requests[0].url.toString())
        assertEquals("""{"jobRole":"서버"}""", requests[0].body.toByteArray().decodeToString())
        assertEquals("""{"jobRole":""}""", requests[1].body.toByteArray().decodeToString())
    }

    @Test
    fun `create interview sends count follow up and custom questions`() = runTest {
        val api = api { { respond("""{"id":"s1","status":"CREATED","mode":"MOCK","followUp":false}""", HttpStatusCode.Created, json) } }
        val session = api.createInterview(CreateInterviewRequest(questionCount = 3, followUp = false, questions = listOf("자기소개")))
        assertEquals(false, session.followUp)
        assertEquals(
            """{"mode":"MOCK","questionCount":3,"followUp":false,"questions":["자기소개"]}""",
            requests.single().body.toByteArray().decodeToString(),
        )
    }

    @Test
    fun `create interview omits null options`() = runTest {
        val api = api { { respond("""{"id":"s1","status":"CREATED"}""", HttpStatusCode.Created, json) } }
        val session = api.createInterview(CreateInterviewRequest(resumeId = "r1"))
        assertEquals(true, session.followUp)
        assertEquals("""{"resumeId":"r1","mode":"MOCK"}""", requests.single().body.toByteArray().decodeToString())
    }

    @Test
    fun `report parses next goal and per question results`() = runTest {
        val api = api {
            {
                respond(
                    """{"id":"x","sessionId":"s1","verdict":"FAIL","verdictLabel":"미역국","overallScore":40,"nextGoal":"수치로 말하기",
                       "contentEvaluated":true,"questions":[
                       {"questionId":"q1","number":1,"depth":0,"question":"자기소개","answer":"안녕","durationMs":42000,
                        "rating":"GOOD","ratingLabel":"좋아요","strength":"명확","improvement":"수치"},
                       {"questionId":"q2","number":1,"depth":1,"question":"꼬리","answer":null,"durationMs":null,"rating":null}],
                       "metrics":{},"createdAt":"t"}""",
                    HttpStatusCode.OK, json,
                )
            }
        }
        val report = api.getReport("s1")
        assertEquals("수치로 말하기", report.nextGoal)
        assertEquals(2, report.questions.size)
        assertEquals("GOOD", report.questions[0].rating)
        assertEquals(42000, report.questions[0].durationMs)
        assertEquals(1, report.questions[1].depth)
        assertNull(report.questions[1].rating)
    }

    @Test
    fun `socket events decode by type`() {
        val q = apiJson.decodeFromString(ServerEvent.serializer(), """{"type":"question","questionId":"q","seq":1,"depth":0,"number":1,"total":5,"text":"안녕"}""")
        assertEquals(ServerEvent.Question("q", 1, 0, 1, 5, "안녕"), q)
        assertEquals(ServerEvent.Finished, apiJson.decodeFromString(ServerEvent.serializer(), """{"type":"finished"}"""))
        val sent = apiJson.encodeToString(ClientEvent.serializer(), ClientEvent.AnswerEnd("q", 1200))
        assertTrue(sent, sent.contains("\"type\":\"answer.end\"") && sent.contains("\"durationMs\":1200"))
        assertEquals("""{"type":"finish"}""", apiJson.encodeToString(ClientEvent.serializer(), ClientEvent.Finish))
    }
}
