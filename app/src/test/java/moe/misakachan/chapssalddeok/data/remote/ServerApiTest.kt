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
    fun `socket events decode by type`() {
        val q = apiJson.decodeFromString(ServerEvent.serializer(), """{"type":"question","questionId":"q","seq":1,"depth":0,"number":1,"total":5,"text":"안녕"}""")
        assertEquals(ServerEvent.Question("q", 1, 0, 1, 5, "안녕"), q)
        assertEquals(ServerEvent.Finished, apiJson.decodeFromString(ServerEvent.serializer(), """{"type":"finished"}"""))
        val sent = apiJson.encodeToString(ClientEvent.serializer(), ClientEvent.AnswerEnd("q", 1200))
        assertTrue(sent, sent.contains("\"type\":\"answer.end\"") && sent.contains("\"durationMs\":1200"))
        assertEquals("""{"type":"finish"}""", apiJson.encodeToString(ClientEvent.serializer(), ClientEvent.Finish))
    }
}
