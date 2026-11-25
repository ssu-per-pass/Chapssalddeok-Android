package moe.misakachan.chapssalddeok.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import moe.misakachan.chapssalddeok.data.user.RemoteUserRepository
import moe.misakachan.chapssalddeok.domain.auth.AuthProvider
import moe.misakachan.chapssalddeok.domain.auth.AuthUser
import moe.misakachan.chapssalddeok.domain.user.ProfileUpdate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class UserProfileStateTest {
    @Test
    fun `profile follows me and update, and clears on sign out`() = runTest {
        val server = MockServer { json("""{"id":"u1","displayName":"민지"}""") }
        val auth = MutableStateFlow<AuthUser?>(AuthUser("u1", null, null, AuthProvider.PASSWORD))
        val repo = RemoteUserRepository(server.api, auth, CoroutineScope(UnconfinedTestDispatcher(testScheduler)))
        assertNull(repo.profile.value)
        repo.me()
        assertEquals("민지", repo.profile.value?.displayName)
        repo.updateProfile(ProfileUpdate(displayName = "민지"))
        assertEquals("u1", repo.profile.value?.id)
        auth.value = null
        assertNull(repo.profile.value)
    }
}
