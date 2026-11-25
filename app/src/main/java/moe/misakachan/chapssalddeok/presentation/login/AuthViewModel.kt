package moe.misakachan.chapssalddeok.presentation.login

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import moe.misakachan.chapssalddeok.domain.auth.AuthRepository
import moe.misakachan.chapssalddeok.domain.auth.AuthUser
import moe.misakachan.chapssalddeok.domain.error.AppError
import moe.misakachan.chapssalddeok.domain.user.ProfileUpdate
import moe.misakachan.chapssalddeok.domain.user.UserRepository

/** 로그인 화면 상태. [user]가 채워지면(서버에 내 정보까지 만든 뒤) 화면이 홈으로 넘어간다. */
data class AuthUiState(
    val busy: Boolean = false,
    val error: String? = null,
    val user: AuthUser? = null,
)

class AuthViewModel(
    private val auth: AuthRepository,
    private val users: UserRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun login(email: String, password: String) {
        validateEmail(email)?.let { return fail(it) }
        validatePassword(password)?.let { return fail(it) }
        run { auth.signInWithEmail(email.trim(), password) }
    }

    fun signup(name: String, email: String, password: String, consent: Boolean) {
        if (name.isBlank()) return fail("이름을 입력해 주세요.")
        validateEmail(email)?.let { return fail(it) }
        validatePassword(password)?.let { return fail(it) }
        if (!consent) return fail("필수 약관에 동의해 주세요.")
        run(name = name.trim()) { auth.signUpWithEmail(name.trim(), email.trim(), password) }
    }

    /** [activityContext]는 계정 선택창을 띄울 때만 쓰고 저장하지 않는다. */
    fun googleSignIn(activityContext: Context) {
        run { auth.signInWithGoogle(activityContext) }
    }

    fun clearError() = _state.update { it.copy(error = null) }

    private fun fail(message: String) = _state.update { it.copy(error = message) }

    private fun validateEmail(email: String) =
        if (EMAIL.matches(email.trim())) null else "이메일 형식이 올바르지 않아요."

    private fun validatePassword(password: String) =
        if (password.length >= MIN_PASSWORD) null else "비밀번호는 ${MIN_PASSWORD}자 이상으로 입력해 주세요."

    /** 로그인/가입 뒤 서버에 내 정보를 만든다(`me()`). 가입이면 이름도 저장한다. */
    private fun run(name: String? = null, signIn: suspend () -> Result<AuthUser>) {
        if (_state.value.busy) return
        _state.update { it.copy(busy = true, error = null) }
        viewModelScope.launch {
            val user = signIn().getOrElse { return@launch fail(it) }
            users.me().onFailure {
                auth.signOut()
                return@launch fail(it)
            }
            if (name != null) users.updateProfile(ProfileUpdate(displayName = name)) // 실패해도 Firebase에 이름이 있어 가입은 유지한다.
            _state.value = AuthUiState(user = user)
        }
    }

    private fun fail(error: Throwable) {
        _state.value = AuthUiState(error = (error as? AppError)?.message ?: AppError.UNKNOWN_MESSAGE)
    }

    private companion object {
        const val MIN_PASSWORD = 6
        val EMAIL = Regex("""^[^@\s]+@[^@\s]+\.[^@\s]+$""")
    }
}
