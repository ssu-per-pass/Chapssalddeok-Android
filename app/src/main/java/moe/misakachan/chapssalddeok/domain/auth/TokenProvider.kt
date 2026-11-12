package moe.misakachan.chapssalddeok.domain.auth

/** 서버 요청에 붙일 Firebase ID 토큰 공급자. 로그인 전이면 null을 돌려준다. */
fun interface TokenProvider {
    suspend fun idToken(): String?
}
