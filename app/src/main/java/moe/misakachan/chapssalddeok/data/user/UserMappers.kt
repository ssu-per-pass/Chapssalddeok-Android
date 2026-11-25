package moe.misakachan.chapssalddeok.data.user

import moe.misakachan.chapssalddeok.data.remote.UpdateProfileRequest
import moe.misakachan.chapssalddeok.data.remote.UserDto
import moe.misakachan.chapssalddeok.domain.user.ProfileUpdate
import moe.misakachan.chapssalddeok.domain.user.UserProfile

internal fun UserDto.toDomain() = UserProfile(id, email, displayName, jobRole, careerLevel, jobStatus)

internal fun ProfileUpdate.toRequest() = UpdateProfileRequest(displayName, email, jobRole, careerLevel, jobStatus)
