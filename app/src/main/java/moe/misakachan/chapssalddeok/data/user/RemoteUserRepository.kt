package moe.misakachan.chapssalddeok.data.user

import moe.misakachan.chapssalddeok.data.error.appResult
import moe.misakachan.chapssalddeok.data.remote.ServerApi
import moe.misakachan.chapssalddeok.domain.user.ProfileUpdate
import moe.misakachan.chapssalddeok.domain.user.UserProfile
import moe.misakachan.chapssalddeok.domain.user.UserRepository

class RemoteUserRepository(private val api: ServerApi) : UserRepository {
    override suspend fun me(): Result<UserProfile> = appResult { api.me().toDomain() }

    override suspend fun updateProfile(update: ProfileUpdate): Result<UserProfile> =
        appResult { api.updateProfile(update.toRequest()).toDomain() }
}
