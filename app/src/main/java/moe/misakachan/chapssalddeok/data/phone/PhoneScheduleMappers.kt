package moe.misakachan.chapssalddeok.data.phone

import moe.misakachan.chapssalddeok.data.remote.PhoneScheduleDto
import moe.misakachan.chapssalddeok.data.remote.parseInstant
import moe.misakachan.chapssalddeok.domain.phone.PhoneSchedule
import moe.misakachan.chapssalddeok.domain.phone.ScheduleStatus

internal fun String.toScheduleStatus(): ScheduleStatus = when (this) {
    "scheduled" -> ScheduleStatus.SCHEDULED
    "started" -> ScheduleStatus.STARTED
    else -> ScheduleStatus.UNKNOWN
}

/** 서버 쿼리(`?status=`)에 쓰는 값. */
internal fun ScheduleStatus.toQuery(): String = name.lowercase()

internal fun PhoneScheduleDto.toDomain() = PhoneSchedule(id, resumeId, jobRole, parseInstant(scheduledAt), status.toScheduleStatus(), sessionId)
