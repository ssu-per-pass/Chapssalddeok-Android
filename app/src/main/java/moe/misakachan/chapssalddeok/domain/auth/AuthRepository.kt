package moe.misakachan.chapssalddeok.domain.auth

import android.content.Context
import kotlinx.coroutines.flow.StateFlow

enum class AuthProvider { GOOGLE, PASSWORD, OTHER }

data class AuthUser(val uid: String, val email: String?, val displayName: String?, val provider: AuthProvider)

/** Firebase 로그인 상태와 계정 동작. 실패는 [moe.misakachan.chapssalddeok.domain.error.AppError]. */
interface AuthRepository {
    /** 로그인한 사용자. 로그아웃 상태면 null. */
    val user: StateFlow<AuthUser?>

    /** [activityContext]는 계정 선택창을 띄울 Activity 컨텍스트다. */
    suspend fun signInWithGoogle(activityContext: Context): Result<AuthUser>

    suspend fun signInWithEmail(email: String, password: String): Result<AuthUser>

    /** 계정을 만들고 이름을 저장한다. */
    suspend fun signUpWithEmail(name: String, email: String, password: String): Result<AuthUser>

    /** 현재 비밀번호로 다시 확인한 뒤 바꾼다. 이메일/비밀번호 계정만 가능하다. */
    suspend fun changePassword(current: String, new: String): Result<Unit>

    fun signOut()
}
