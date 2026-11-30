package moe.misakachan.chapssalddeok.presentation.phone

import moe.misakachan.chapssalddeok.domain.error.AppError
import moe.misakachan.chapssalddeok.domain.interview.InterviewMode
import moe.misakachan.chapssalddeok.domain.interview.InterviewOptions
import moe.misakachan.chapssalddeok.domain.phone.PhoneScheduleRepository
import moe.misakachan.chapssalddeok.domain.phone.ScheduleStatus
import moe.misakachan.chapssalddeok.presentation.interview.InterviewStarter
import moe.misakachan.chapssalddeok.presentation.interview.RoomLaunchConfig

/**
 * 예약 알림을 눌렀을 때 전화면접을 시작한다. 알림에는 예약 id만 있으므로 대기 중 목록에서 이력서·직무를 찾아
 * `mode = PHONE`, `scheduleId`로 면접을 만든다. 실전·음성 전용으로 연다. 이미 시작·취소된 예약이면 `schedule_not_available`.
 */
class PhoneInterviewLauncher(
    private val phones: PhoneScheduleRepository,
    private val starter: InterviewStarter,
) {
    /** 성공하면 세션 id. 실패는 AppError. */
    suspend fun start(scheduleId: String): Result<String> {
        val schedule = phones.list(ScheduleStatus.SCHEDULED).getOrElse { return Result.failure(it) }
            .firstOrNull { it.id == scheduleId }
            ?: return Result.failure(AppError.fromCode("schedule_not_available"))
        val role = schedule.jobRole?.takeIf { it.isNotBlank() }
        val options = InterviewOptions(resumeId = schedule.resumeId, jobRole = role, mode = InterviewMode.PHONE, scheduleId = schedule.id)
        return starter.start(options, RoomLaunchConfig(practice = false, video = false, immersive = false, jobRole = role.orEmpty(), phoneCall = true))
    }
}
