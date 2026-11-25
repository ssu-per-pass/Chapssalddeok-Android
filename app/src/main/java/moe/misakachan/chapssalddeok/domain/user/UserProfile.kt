package moe.misakachan.chapssalddeok.domain.user

/** 서버에 저장된 내 정보. 값이 없으면 null. */
data class UserProfile(
    val id: String,
    val email: String?,
    val displayName: String?,
    val jobRole: String?,
    val careerLevel: String?,
    val jobStatus: String?,
)

/** 프로필 수정 요청. null인 필드는 그대로 두고, 빈 문자열은 서버 값을 지운다. */
data class ProfileUpdate(
    val displayName: String? = null,
    val email: String? = null,
    val jobRole: String? = null,
    val careerLevel: String? = null,
    val jobStatus: String? = null,
)
