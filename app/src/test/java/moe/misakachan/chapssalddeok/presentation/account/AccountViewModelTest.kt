package moe.misakachan.chapssalddeok.presentation.account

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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AccountViewModelTest {
    private val profile = UserProfile("u1", "a@b.com", "민지", "백엔드", "경력", "재직 중")

    private class FakeUsers(var result: Result<UserProfile>, initial: UserProfile? = null) : UserRepository {
        override val profile = MutableStateFlow(initial)
        var meCalls = 0
        val updates = mutableListOf<ProfileUpdate>()
        override suspend fun me() = result.also { meCalls++; it.onSuccess { p -> profile.value = p } }
        override suspend fun updateProfile(update: ProfileUpdate) = result.also { updates += update; it.onSuccess { p -> profile.value = p } }
    }

    private class FakeAuth(provider: AuthProvider, var passwordResult: Result<Unit> = Result.success(Unit)) : AuthRepository {
        override val user: StateFlow<AuthUser?> = MutableStateFlow(AuthUser("u1", "a@b.com", "민지", provider))
        val passwordCalls = mutableListOf<Pair<String, String>>()
        var signOuts = 0
        override suspend fun signInWithGoogle(activityContext: Context): Result<AuthUser> = error("unused")
        override suspend fun signInWithEmail(email: String, password: String): Result<AuthUser> = error("unused")
        override suspend fun signUpWithEmail(name: String, email: String, password: String): Result<AuthUser> = error("unused")
        override suspend fun changePassword(current: String, new: String): Result<Unit> {
            passwordCalls += current to new
            return passwordResult
        }
        override fun signOut() { signOuts++ }
    }

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun loadsProfileWhenMissingAndMapsJob() {
        val users = FakeUsers(Result.success(profile))
        val vm = AccountViewModel(users, FakeAuth(AuthProvider.PASSWORD))
        val state = vm.uiState.value
        assertEquals(1, users.meCalls)
        assertTrue(state.loaded)
        assertEquals("민지", state.name)
        assertEquals("a@b.com", state.email)
        assertEquals(JobProfile("백엔드", "경력", "재직 중"), state.job)
    }

    @Test fun missingJobFieldsFallBackToDefaults() {
        val users = FakeUsers(Result.success(profile.copy(jobRole = null, careerLevel = null, jobStatus = "")))
        val job = AccountViewModel(users, FakeAuth(AuthProvider.PASSWORD)).uiState.value.job
        assertEquals(JobProfile(role = "", experience = "신입", status = "취업 준비 중"), job)
    }

    @Test fun doesNotReloadWhenProfileAlreadyKnown() {
        val users = FakeUsers(Result.success(profile), initial = profile)
        AccountViewModel(users, FakeAuth(AuthProvider.PASSWORD))
        assertEquals(0, users.meCalls)
    }

    @Test fun loadFailureShowsMessageAndRetryRecovers() {
        val users = FakeUsers(Result.failure(AppError.network()))
        val vm = AccountViewModel(users, FakeAuth(AuthProvider.PASSWORD))
        assertFalse(vm.uiState.value.loaded)
        assertEquals("인터넷 연결을 확인해 주세요.", vm.uiState.value.error)
        users.result = Result.success(profile)
        vm.load()
        assertTrue(vm.uiState.value.loaded)
        assertNull(vm.uiState.value.error)
    }

    @Test fun saveJobSendsRoleCareerAndStatusAndCallsBackOnSuccess() {
        val users = FakeUsers(Result.success(profile), initial = profile)
        val vm = AccountViewModel(users, FakeAuth(AuthProvider.PASSWORD))
        var done = 0
        vm.saveJob(JobProfile("안드로이드 개발", "신입", "취업 준비 중")) { done++ }
        assertEquals(listOf(ProfileUpdate(jobRole = "안드로이드 개발", careerLevel = "신입", jobStatus = "취업 준비 중")), users.updates)
        assertEquals(1, done)
        assertFalse(vm.uiState.value.saving)
    }

    @Test fun saveBasicSendsNameAndEmail() {
        val users = FakeUsers(Result.success(profile), initial = profile)
        val vm = AccountViewModel(users, FakeAuth(AuthProvider.PASSWORD))
        vm.saveBasic("지수", "j@b.com") {}
        assertEquals(listOf(ProfileUpdate(displayName = "지수", email = "j@b.com")), users.updates)
    }

    @Test fun saveFailureShowsErrorAndDoesNotCallBack() {
        val users = FakeUsers(Result.failure(AppError.fromCode("invalid_profile")), initial = profile)
        val vm = AccountViewModel(users, FakeAuth(AuthProvider.PASSWORD))
        var done = 0
        vm.saveBasic("지수", "bad") { done++ }
        assertEquals(0, done)
        assertEquals("입력한 정보가 너무 길거나 이메일 형식이 올바르지 않아요.", vm.uiState.value.error)
        assertFalse(vm.uiState.value.saving)
        vm.clearError()
        assertNull(vm.uiState.value.error)
    }

    @Test fun passwordChangeOnlyForPasswordUsers() {
        val google = FakeAuth(AuthProvider.GOOGLE)
        val vm = AccountViewModel(FakeUsers(Result.success(profile), initial = profile), google)
        assertFalse(vm.uiState.value.canChangePassword)
        var done = 0
        vm.changePassword("old", "new") { done++ }
        assertTrue(google.passwordCalls.isEmpty())
        assertEquals(0, done)
        assertEquals("비밀번호는 이메일로 가입한 계정에서만 바꿀 수 있어요.", vm.uiState.value.error)

        val password = FakeAuth(AuthProvider.PASSWORD)
        val vm2 = AccountViewModel(FakeUsers(Result.success(profile), initial = profile), password)
        assertTrue(vm2.uiState.value.canChangePassword)
        vm2.changePassword("old", "new") { done++ }
        assertEquals(listOf("old" to "new"), password.passwordCalls)
        assertEquals(1, done)
    }

    @Test fun passwordErrorIsSurfaced() {
        val auth = FakeAuth(AuthProvider.PASSWORD, Result.failure(AppError(AppError.Kind.AUTH, "현재 비밀번호가 맞지 않아요.", "ERROR_WRONG_PASSWORD")))
        val vm = AccountViewModel(FakeUsers(Result.success(profile), initial = profile), auth)
        var done = 0
        vm.changePassword("bad", "new") { done++ }
        assertEquals("현재 비밀번호가 맞지 않아요.", vm.uiState.value.error)
        assertEquals(0, done)
    }

    @Test fun signOutDelegatesToAuth() {
        val auth = FakeAuth(AuthProvider.PASSWORD)
        AccountViewModel(FakeUsers(Result.success(profile), initial = profile), auth).signOut()
        assertEquals(1, auth.signOuts)
    }
}
