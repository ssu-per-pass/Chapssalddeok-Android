package moe.misakachan.chapssalddeok.domain.phone

import java.time.Instant

/** 대기 중인 전화 면접 예약은 사용자당 이만큼까지(서버 제한). */
const val MAX_SCHEDULES = 10

enum class ScheduleStatus { SCHEDULED, STARTED, UNKNOWN }

data class PhoneSchedule(
    val id: String,
    val resumeId: String?,
    val jobRole: String?,
    val scheduledAt: Instant,
    val status: ScheduleStatus,
    /** 면접이 시작된 뒤 연결되는 세션. */
    val sessionId: String?,
)
