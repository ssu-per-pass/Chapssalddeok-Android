package moe.misakachan.chapssalddeok.data.auth

import android.content.Context
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import moe.misakachan.chapssalddeok.data.error.appResult
import moe.misakachan.chapssalddeok.domain.auth.AuthProvider
import moe.misakachan.chapssalddeok.domain.auth.AuthRepository
import moe.misakachan.chapssalddeok.domain.auth.AuthUser
import moe.misakachan.chapssalddeok.domain.error.AppError

/** [FirebaseAuth]와 [GoogleSignIn]을 감싼 [AuthRepository]. Firebase에 의존하므로 단위 테스트 대상이 아니다. */
class FirebaseAuthRepository(
    private val google: GoogleSignIn,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
) : AuthRepository {
    private val _user = MutableStateFlow(auth.currentUser?.toAuthUser())
    override val user: StateFlow<AuthUser?> = _user.asStateFlow()

    init {
        auth.addAuthStateListener { _user.value = it.currentUser?.toAuthUser() }
    }

    override suspend fun signInWithGoogle(activityContext: Context): Result<AuthUser> = appResult {
        google.signIn(activityContext)
        signedInUser()
    }

    override suspend fun signInWithEmail(email: String, password: String): Result<AuthUser> = appResult {
        auth.signInWithEmailAndPassword(email.trim(), password).await()
        signedInUser()
    }

    override suspend fun signUpWithEmail(name: String, email: String, password: String): Result<AuthUser> = appResult {
        val created = checkNotNull(auth.createUserWithEmailAndPassword(email.trim(), password).await().user)
        created.updateProfile(userProfileChangeRequest { displayName = name.trim() }).await()
        // 이름이 담긴 새 ID 토큰을 받아 두어야 서버가 첫 호출부터 이름을 알 수 있다. 프로필 변경은 상태 리스너가 알려 주지 않는다.
        created.getIdToken(true).await()
        signedInUser()
    }

    override suspend fun changePassword(current: String, new: String): Result<Unit> = appResult {
        val user = auth.currentUser ?: throw AppError.notSignedIn()
        val email = user.email
        if (email == null || user.providerData.none { it.providerId == EmailAuthProvider.PROVIDER_ID }) {
            throw AppError(AppError.Kind.AUTH, "이메일로 가입한 계정만 비밀번호를 바꿀 수 있어요.", "password_not_supported")
        }
        user.reauthenticate(EmailAuthProvider.getCredential(email, current)).await()
        user.updatePassword(new).await()
    }

    override fun signOut() {
        auth.signOut()
    }

    private fun signedInUser(): AuthUser {
        val user = auth.currentUser?.toAuthUser() ?: throw AppError.notSignedIn()
        _user.value = user
        return user
    }
}

private fun FirebaseUser.toAuthUser(): AuthUser {
    val providers = providerData.map { it.providerId }
    val provider = when {
        "google.com" in providers -> AuthProvider.GOOGLE
        EmailAuthProvider.PROVIDER_ID in providers -> AuthProvider.PASSWORD
        else -> AuthProvider.OTHER
    }
    return AuthUser(uid, email, displayName, provider)
}
