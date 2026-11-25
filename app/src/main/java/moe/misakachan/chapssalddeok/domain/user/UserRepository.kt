package moe.misakachan.chapssalddeok.domain.user

/** 내 프로필(`/api/v1/me`). 실패는 [moe.misakachan.chapssalddeok.domain.error.AppError]. */
interface UserRepository {
    suspend fun me(): Result<UserProfile>

    suspend fun updateProfile(update: ProfileUpdate): Result<UserProfile>
}
