package moe.misakachan.chapssalddeok.domain.phone

import java.time.Instant

/**
 * 서버의 대기 중 예약과 기기 알람을 맞춘다. 재설치·기기 변경·재부팅 뒤에도 목록을 기준으로 알람을 다시 만들고,
 * 서버에 더 이상 없는(취소·시작된) 예약의 알람은 지운다.
 */
class PhoneScheduleSync(
    private val phones: PhoneScheduleRepository,
    private val alarms: ScheduleAlarms,
    private val now: () -> Instant = Instant::now,
) {
    /** 서버에서 대기 중 예약을 받아 알람을 맞춘다. */
    suspend fun sync(): Result<Unit> = phones.list(ScheduleStatus.SCHEDULED).map { reconcile(it) }

    /** 이미 받은 목록으로 알람을 맞춘다. 지난 시각의 예약은 알람을 만들지 않는다. */
    fun reconcile(schedules: List<PhoneSchedule>) {
        val upcoming = schedules.filter { it.status == ScheduleStatus.SCHEDULED && it.scheduledAt.isAfter(now()) }
        val keep = upcoming.map { it.id }.toSet()
        alarms.scheduledIds().filterNot { it in keep }.forEach(alarms::cancel)
        upcoming.forEach { alarms.schedule(it.id, it.scheduledAt) }
    }

    /** 로그아웃 때: 이 기기의 예약 알람을 모두 지운다. */
    fun clear() = alarms.scheduledIds().forEach(alarms::cancel)
}
