package moe.misakachan.chapssalddeok.data.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

/** Google 계정으로 Firebase에 로그인한다. 화면(Activity) 컨텍스트가 있어야 계정 선택창을 띄울 수 있다. */
class GoogleSignIn(private val auth: FirebaseAuth = FirebaseAuth.getInstance()) {
    val currentEmail: String? get() = auth.currentUser?.email
    val isSignedIn: Boolean get() = auth.currentUser != null

    /**
     * 웹 클라이언트 ID는 google-services.json에 Google 로그인용 oauth_client가 있어야 플러그인이 만들어 준다.
     * 없으면 Firebase 콘솔에서 Google 로그인을 켜고 SHA-1을 등록한 뒤 json을 다시 받아야 한다.
     */
    suspend fun signIn(activityContext: Context): String? {
        val id = activityContext.resources.getIdentifier("default_web_client_id", "string", activityContext.packageName)
        check(id != 0) { "default_web_client_id가 없습니다. google-services.json에 Google 로그인(oauth_client)이 빠져 있습니다." }
        val option = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(activityContext.getString(id))
            .build()
        val result = CredentialManager.create(activityContext)
            .getCredential(activityContext, GetCredentialRequest.Builder().addCredentialOption(option).build())
        val credential = result.credential
        check(credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            "예상하지 못한 자격 증명 형식입니다."
        }
        val googleToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
        return auth.signInWithCredential(GoogleAuthProvider.getCredential(googleToken, null)).await().user?.email
    }

    fun signOut() = auth.signOut()
}
