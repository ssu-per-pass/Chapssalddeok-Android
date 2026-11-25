package moe.misakachan.chapssalddeok.presentation.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import moe.misakachan.chapssalddeok.domain.auth.AuthProvider
import moe.misakachan.chapssalddeok.domain.auth.AuthRepository
import moe.misakachan.chapssalddeok.domain.auth.AuthUser
import moe.misakachan.chapssalddeok.domain.error.AppError
import moe.misakachan.chapssalddeok.domain.user.ProfileUpdate
import moe.misakachan.chapssalddeok.domain.user.UserProfile
import moe.misakachan.chapssalddeok.domain.user.UserRepository

/**
 * 마이페이지 계열 화면 상태. [loaded]가 false면 프로필을 아직 못 불러온 것이고(불러오는 중이거나 [error]),
 * [canChangePassword]는 이메일/비밀번호 계정일 때만 true다.
 */
internal data class AccountUiState(
    val loaded: Boolean = false,
    val name: String = "",
    val email: String = "",
    val job: JobProfile = JobProfile(),
    val canChangePassword: Boolean = false,
    val saving: Boolean = false,
    val error: String? = null,
)

/** 프로필 보기·수정과 비밀번호 변경. 저장이 성공했을 때만 `onSuccess`를 불러 화면이 닫히게 한다. */
internal class AccountViewModel(
    private val users: UserRepository,
    private val auth: AuthRepository,
) : ViewModel() {
    private data class Operation(val saving: Boolean = false, val error: String? = null)

    private val operation = MutableStateFlow(Operation())

    val uiState: StateFlow<AccountUiState> = combine(users.profile, auth.user, operation, ::build)
        .stateIn(viewModelScope, SharingStarted.Eagerly, build(users.profile.value, auth.user.value, operation.value))

    init {
        if (users.profile.value == null) load()
    }

    /** 프로필을 서버에서 다시 불러온다. */
    fun load() = launchOperation { users.me() }

    fun saveBasic(name: String, email: String, onSuccess: () -> Unit) =
        launchOperation(onSuccess) { users.updateProfile(ProfileUpdate(displayName = name, email = email)) }

    fun saveJob(job: JobProfile, onSuccess: () -> Unit) = launchOperation(onSuccess) {
        users.updateProfile(ProfileUpdate(jobRole = job.role, careerLevel = job.experience, jobStatus = job.status))
    }

    fun changePassword(current: String, new: String, onSuccess: () -> Unit) {
        if (auth.user.value?.provider != AuthProvider.PASSWORD) {
            operation.update { it.copy(error = "비밀번호는 이메일로 가입한 계정에서만 바꿀 수 있어요.") }
            return
        }
        launchOperation(onSuccess) { auth.changePassword(current, new) }
    }

    fun clearError() = operation.update { it.copy(error = null) }

    fun signOut() = auth.signOut()

    private fun launchOperation(onSuccess: () -> Unit = {}, block: suspend () -> Result<*>) {
        if (operation.value.saving) return
        operation.value = Operation(saving = true)
        viewModelScope.launch {
            val result = block()
            operation.value = Operation(error = result.exceptionOrNull()?.let { (it as? AppError)?.message ?: AppError.UNKNOWN_MESSAGE })
            if (result.isSuccess) onSuccess()
        }
    }

    private fun build(profile: UserProfile?, user: AuthUser?, op: Operation) = AccountUiState(
        loaded = profile != null,
        name = profile?.displayName?.takeIf { it.isNotBlank() }
            ?: user?.displayName?.takeIf { it.isNotBlank() }
            ?: (profile?.email ?: user?.email)?.substringBefore('@').orEmpty(),
        email = profile?.email ?: user?.email.orEmpty(),
        job = JobProfile(
            role = profile?.jobRole.orEmpty(),
            experience = profile?.careerLevel?.takeIf { it.isNotBlank() } ?: JobProfile().experience,
            status = profile?.jobStatus?.takeIf { it.isNotBlank() } ?: JobProfile().status,
        ),
        canChangePassword = user?.provider == AuthProvider.PASSWORD,
        saving = op.saving,
        error = op.error,
    )
}
