package moe.misakachan.chapssalddeok.presentation.login

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import moe.misakachan.chapssalddeok.domain.auth.AuthProvider
import moe.misakachan.chapssalddeok.domain.auth.AuthRepository
import moe.misakachan.chapssalddeok.domain.auth.AuthUser
import moe.misakachan.chapssalddeok.domain.error.AppError
import moe.misakachan.chapssalddeok.domain.user.ProfileUpdate
import moe.misakachan.chapssalddeok.domain.user.UserProfile
import moe.misakachan.chapssalddeok.domain.user.UserRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {
    private val authUser = AuthUser("u1", "a@b.com", "민지", AuthProvider.PASSWORD)
    private val profile = UserProfile("u1", "a@b.com", "민지", null, null, null)

    private class FakeAuth(var result: Result<AuthUser>) : AuthRepository {
        var calls = 0
        var signOuts = 0
        override val user: StateFlow<AuthUser?> = MutableStateFlow(null)
        override suspend fun signInWithGoogle(activityContext: Context) = result.also { calls++ }
        override suspend fun signInWithEmail(email: String, password: String) = result.also { calls++ }
        override suspend fun signUpWithEmail(name: String, email: String, password: String) = result.also { calls++ }
        override suspend fun changePassword(current: String, new: String) = Result.success(Unit)
        override fun signOut() { signOuts++ }
    }

    private class FakeUsers(var me: Result<UserProfile>) : UserRepository {
        override val profile = MutableStateFlow<UserProfile?>(null)
        var meCalls = 0
        val updates = mutableListOf<ProfileUpdate>()
        override suspend fun me() = me.also { meCalls++ }
        override suspend fun updateProfile(update: ProfileUpdate): Result<UserProfile> {
            updates += update
            return me
        }
    }

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun invalidInputNeverCallsRepository() {
        val auth = FakeAuth(Result.success(authUser)); val users = FakeUsers(Result.success(profile))
        val vm = AuthViewModel(auth, users)
        vm.login("not-an-email", "123456")
        assertEquals("이메일 형식이 올바르지 않아요.", vm.state.value.error)
        vm.login("a@b.com", "123")
        assertNotNull(vm.state.value.error)
        vm.signup(" ", "a@b.com", "123456", true)
        assertEquals("이름을 입력해 주세요.", vm.state.value.error)
        vm.signup("민지", "a@b.com", "123456", false)
        assertEquals("필수 약관에 동의해 주세요.", vm.state.value.error)
        assertEquals(0, auth.calls); assertEquals(0, users.meCalls)
        vm.clearError()
        assertNull(vm.state.value.error)
    }

    @Test fun loginSuccessCallsMe() {
        val auth = FakeAuth(Result.success(authUser)); val users = FakeUsers(Result.success(profile))
        val vm = AuthViewModel(auth, users)
        vm.login("a@b.com", "123456")
        assertEquals(authUser, vm.state.value.user)
        assertFalse(vm.state.value.busy)
        assertEquals(1, users.meCalls)
        assertEquals(0, users.updates.size)
    }

    @Test fun signupCallsMeAndUpdatesName() {
        val auth = FakeAuth(Result.success(authUser)); val users = FakeUsers(Result.success(profile))
        val vm = AuthViewModel(auth, users)
        vm.signup(" 민지 ", "a@b.com", "123456", true)
        assertEquals(authUser, vm.state.value.user)
        assertEquals(1, users.meCalls)
        assertEquals(listOf(ProfileUpdate(displayName = "민지")), users.updates)
    }

    @Test fun authFailureShowsAppErrorMessage() {
        val auth = FakeAuth(Result.failure(AppError(AppError.Kind.AUTH, "이미 가입된 이메일이에요.", "ERROR_EMAIL_ALREADY_IN_USE")))
        val users = FakeUsers(Result.success(profile))
        val vm = AuthViewModel(auth, users)
        vm.signup("민지", "a@b.com", "123456", true)
        assertEquals("이미 가입된 이메일이에요.", vm.state.value.error)
        assertNull(vm.state.value.user)
        assertFalse(vm.state.value.busy)
        assertEquals(0, users.meCalls)
    }

    @Test fun meFailureSignsOutAndShowsMessage() {
        val auth = FakeAuth(Result.success(authUser)); val users = FakeUsers(Result.failure(AppError.network()))
        val vm = AuthViewModel(auth, users)
        vm.login("a@b.com", "123456")
        assertEquals("인터넷 연결을 확인해 주세요.", vm.state.value.error)
        assertNull(vm.state.value.user)
        assertEquals(1, auth.signOuts)
    }
}
