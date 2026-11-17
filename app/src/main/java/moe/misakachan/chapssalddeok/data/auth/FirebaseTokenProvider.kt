package moe.misakachan.chapssalddeok.data.auth

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import moe.misakachan.chapssalddeok.domain.auth.TokenProvider

/**
 * 현재 Firebase 사용자의 ID 토큰. SDK가 만료 직전에 알아서 갱신하므로 매 요청마다 불러도 된다.
 * 로그인되어 있지 않으면 null.
 */
class FirebaseTokenProvider(private val auth: FirebaseAuth = FirebaseAuth.getInstance()) : TokenProvider {
    override suspend fun idToken(): String? = auth.currentUser?.getIdToken(false)?.await()?.token
}
