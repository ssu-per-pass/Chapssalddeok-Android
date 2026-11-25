package moe.misakachan.chapssalddeok.data.error

import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import kotlinx.coroutines.CancellationException
import moe.misakachan.chapssalddeok.data.remote.ApiException
import moe.misakachan.chapssalddeok.data.remote.NotSignedInException
import moe.misakachan.chapssalddeok.domain.error.AppError
import java.io.IOException
import java.net.SocketTimeoutException

/**
 * 저장소가 만든 모든 실패를 [AppError]로 바꾸는 단 하나의 자리.
 * 서버 오류 코드, 로그인 안 됨, 네트워크·시간 초과, Firebase·Google 로그인 오류를 다룬다.
 */
internal fun Throwable.toAppError(): AppError = when (this) {
    is AppError -> this
    is ApiException -> statusFallback(status, code, this)
    is NotSignedInException -> AppError.notSignedIn(this)
    is HttpRequestTimeoutException, is ConnectTimeoutException, is SocketTimeoutException -> AppError.timeout(this)
    is FirebaseNetworkException -> AppError.network(this)
    is FirebaseTooManyRequestsException -> authError("ERROR_TOO_MANY_REQUESTS", this)
    is FirebaseAuthException -> authError(errorCode, this)
    is GetCredentialCancellationException -> AppError(AppError.Kind.CANCELLED, "로그인을 취소했어요.", "google_cancelled", this)
    is NoCredentialException -> AppError(AppError.Kind.AUTH, "사용할 수 있는 Google 계정이 없어요. 기기에 계정을 추가해 주세요.", "google_no_credential", this)
    is GetCredentialException -> AppError(AppError.Kind.AUTH, "Google 로그인에 실패했어요. 잠시 후 다시 시도해 주세요.", "google_failed", this)
    is IOException -> AppError.network(this)
    else -> AppError.unknown(this)
}

/** 모르는 서버 코드(`http_502` 등)는 HTTP 상태로 짐작해 안내한다. */
private fun statusFallback(status: Int, code: String, cause: Throwable): AppError {
    val known = AppError.fromCode(code, cause)
    if (known.kind != AppError.Kind.UNKNOWN) return known
    return when {
        status == 401 -> AppError.fromCode("unauthorized", cause)
        status >= 500 -> AppError.fromCode("internal_error", cause)
        else -> known
    }
}

/** Firebase 인증 오류 코드(`ERROR_*`)를 한국어 안내로 바꾼다. */
internal fun authError(code: String, cause: Throwable? = null): AppError {
    val message = when (code) {
        "ERROR_INVALID_EMAIL" -> "이메일 형식이 올바르지 않아요."
        "ERROR_WRONG_PASSWORD", "ERROR_INVALID_CREDENTIAL", "ERROR_USER_NOT_FOUND" -> "이메일 또는 비밀번호가 올바르지 않아요."
        "ERROR_EMAIL_ALREADY_IN_USE" -> "이미 가입된 이메일이에요."
        "ERROR_WEAK_PASSWORD" -> "비밀번호는 6자 이상으로 정해 주세요."
        "ERROR_OPERATION_NOT_ALLOWED" -> "이 로그인 방법은 아직 사용할 수 없어요. 다른 방법으로 시도해 주세요."
        "ERROR_USER_DISABLED" -> "사용이 중지된 계정이에요."
        "ERROR_TOO_MANY_REQUESTS" -> "시도가 너무 많아요. 잠시 후 다시 시도해 주세요."
        "ERROR_REQUIRES_RECENT_LOGIN", "ERROR_USER_TOKEN_EXPIRED" -> "보안을 위해 다시 로그인해 주세요."
        else -> "로그인에 실패했어요. 잠시 후 다시 시도해 주세요."
    }
    val kind = if (code == "ERROR_REQUIRES_RECENT_LOGIN" || code == "ERROR_USER_TOKEN_EXPIRED") AppError.Kind.NOT_SIGNED_IN else AppError.Kind.AUTH
    return AppError(kind, message, code, cause)
}

/**
 * 저장소 함수의 공통 틀. 성공은 `Result.success`, 실패는 [AppError]가 든 `Result.failure`로 돌려준다.
 * 코루틴 취소는 삼키지 않고 그대로 던진다.
 */
internal suspend inline fun <T> appResult(block: () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Throwable) {
    Result.failure(e.toAppError())
}
