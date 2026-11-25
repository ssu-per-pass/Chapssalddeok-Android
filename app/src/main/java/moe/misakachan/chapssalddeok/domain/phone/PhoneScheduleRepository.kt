package moe.misakachan.chapssalddeok.domain.phone

import java.time.Instant

/** 전화 면접 예약. 알람은 앱이 직접 울리므로 저장소는 서버 기록만 다룬다. 실패는 [moe.misakachan.chapssalddeok.domain.error.AppError]. */
interface PhoneScheduleRepository {
    /** 시각 순 목록. [status]로 거를 수 있다. */
    suspend fun list(status: ScheduleStatus? = null): Result<List<PhoneSchedule>>

    /** 예약한다. [scheduledAt]은 지금부터 1분~30일 뒤여야 한다. */
    suspend fun create(resumeId: String, jobRole: String?, scheduledAt: Instant): Result<PhoneSchedule>

    /** 예약을 취소(삭제)한다. 로컬 알람 취소는 호출하는 쪽이 한다. */
    suspend fun cancel(id: String): Result<Unit>
}
