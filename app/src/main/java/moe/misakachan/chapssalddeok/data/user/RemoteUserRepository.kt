package moe.misakachan.chapssalddeok.data.user

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch
import moe.misakachan.chapssalddeok.data.error.appResult
import moe.misakachan.chapssalddeok.data.remote.ServerApi
import moe.misakachan.chapssalddeok.domain.auth.AuthUser
import moe.misakachan.chapssalddeok.domain.user.ProfileUpdate
import moe.misakachan.chapssalddeok.domain.user.UserProfile
import moe.misakachan.chapssalddeok.domain.user.UserRepository

/** [authUser]가 null(로그아웃)이 되면 [profile]을 비운다. */
class RemoteUserRepository(
    private val api: ServerApi,
    authUser: Flow<AuthUser?> = emptyFlow(),
    scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
) : UserRepository {
    private val _profile = MutableStateFlow<UserProfile?>(null)
    override val profile: StateFlow<UserProfile?> = _profile.asStateFlow()

    init {
        scope.launch { authUser.collect { if (it == null) _profile.value = null } }
    }

    override suspend fun me(): Result<UserProfile> =
        appResult { api.me().toDomain() }.onSuccess { _profile.value = it }

    override suspend fun updateProfile(update: ProfileUpdate): Result<UserProfile> =
        appResult { api.updateProfile(update.toRequest()).toDomain() }.onSuccess { _profile.value = it }
}
