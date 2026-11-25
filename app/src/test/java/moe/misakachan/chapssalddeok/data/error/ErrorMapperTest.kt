package moe.misakachan.chapssalddeok.data.error

import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.http.takeFrom
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import moe.misakachan.chapssalddeok.data.remote.ApiException
import moe.misakachan.chapssalddeok.data.remote.NotSignedInException
import moe.misakachan.chapssalddeok.domain.error.AppError
import moe.misakachan.chapssalddeok.domain.error.AppError.Kind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class ErrorMapperTest {
    /** docs/api.md의 REST 오류 코드와 WebSocket 오류 코드(`bad_event` 제외)는 모두 한국어 안내가 있어야 한다. */
    private val documentedCodes = listOf(
        "unauthorized", "invalid_pdf", "missing_file", "invalid_mode", "invalid_job_role", "bad_request",
        "invalid_question_count", "invalid_questions", "invalid_profile", "resume_limit_reached", "payload_too_large",
        "no_text", "too_many_pages", "not_found", "database_unconfigured", "auth_unconfigured", "ai_unconfigured",
        "ai_unavailable", "invalid_schedule_time", "schedule_limit_reached", "schedule_not_available", "not_finished",
        "no_answers", "report_not_found", "internal_error",
        "session_busy", "no_questions", "wrong_question", "answer_empty", "answer_too_long", "stt_unavailable",
    )

    @Test
    fun `every documented code has a korean message and a specific kind`() {
        for (code in documentedCodes) {
            val error = AppError.fromCode(code)
            assertEquals(code, error.code)
            assertTrue("$code: ${error.message}", error.message.any { it in '가'..'힣' })
            assertFalse("$code should not be UNKNOWN", error.kind == Kind.UNKNOWN)
        }
    }

    @Test
    fun `api exception maps by code`() {
        val error = ApiException(409, "resume_limit_reached", "too many").toAppError()
        assertEquals(Kind.LIMIT, error.kind)
        assertEquals("resume_limit_reached", error.code)
        assertTrue(error.message.contains("5개"))
    }

    @Test
    fun `unknown code falls back to the http status`() {
        assertEquals(Kind.NOT_SIGNED_IN, ApiException(401, "http_401", "x").toAppError().kind)
        assertEquals(Kind.UNAVAILABLE, ApiException(502, "http_502", "x").toAppError().kind)
        val other = ApiException(418, "teapot", "x").toAppError()
        assertEquals(Kind.UNKNOWN, other.kind)
        assertEquals(AppError.UNKNOWN_MESSAGE, other.message)
    }

    @Test
    fun `not signed in, timeouts and io errors`() {
        assertEquals(Kind.NOT_SIGNED_IN, NotSignedInException().toAppError().kind)
        assertEquals(Kind.TIMEOUT, SocketTimeoutException("t").toAppError().kind)
        assertEquals(Kind.NETWORK, UnknownHostException("h").toAppError().kind)
        assertEquals(Kind.NETWORK, IOException("io").toAppError().kind)
        assertEquals(Kind.UNKNOWN, IllegalStateException("boom").toAppError().kind)
    }

    @Test
    fun `app error passes through unchanged`() {
        val original = AppError.network()
        assertSame(original, original.toAppError())
    }

    @Test
    fun `firebase codes map to korean auth messages`() {
        val wrong = authError("ERROR_INVALID_CREDENTIAL")
        assertEquals(Kind.AUTH, wrong.kind)
        assertEquals("이메일 또는 비밀번호가 올바르지 않아요.", wrong.message)
        assertEquals("이미 가입된 이메일이에요.", authError("ERROR_EMAIL_ALREADY_IN_USE").message)
        assertEquals(Kind.NOT_SIGNED_IN, authError("ERROR_REQUIRES_RECENT_LOGIN").kind)
        assertEquals(Kind.AUTH, authError("ERROR_SOMETHING_NEW").kind)
    }

    @Test
    fun `appResult wraps failures and rethrows cancellation`() = runTest {
        val failure = appResult<Unit> { throw SocketTimeoutException() }
        assertEquals(Kind.TIMEOUT, (failure.exceptionOrNull() as AppError).kind)
        assertEquals(5, appResult { 5 }.getOrNull())
        assertThrows(CancellationException::class.java) { kotlinx.coroutines.runBlocking { appResult<Unit> { throw CancellationException("c") } } }
    }

    @Test
    fun `ktor request timeout is a timeout`() {
        val request = io.ktor.client.request.HttpRequestBuilder().apply { url.takeFrom("https://example.test/") }
        assertEquals(Kind.TIMEOUT, HttpRequestTimeoutException(request).toAppError().kind)
    }
}
