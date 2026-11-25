package moe.misakachan.chapssalddeok.domain.user

import kotlinx.coroutines.flow.StateFlow

/** 내 프로필(`/api/v1/me`). 실패는 [moe.misakachan.chapssalddeok.domain.error.AppError]. */
interface UserRepository {
    /**
     * 앱 전체가 함께 보는 현재 프로필. [me]·[updateProfile]이 성공하면 갱신되고,
     * 로그아웃하면 null로 돌아간다. 아직 불러오지 않았으면 null.
     */
    val profile: StateFlow<UserProfile?>

    suspend fun me(): Result<UserProfile>

    suspend fun updateProfile(update: ProfileUpdate): Result<UserProfile>
}
