package moe.misakachan.chapssalddeok.domain.phone

import java.time.Instant

/** 예약 시각에 울리는 기기 로컬 알람. 서버 예약과 별개로 기기에 등록하며, 같은 id로 다시 등록하면 시각만 바뀐다. */
interface ScheduleAlarms {
    fun schedule(id: String, at: Instant)

    fun cancel(id: String)

    /** 지금 등록되어 있다고 기억하는 예약 id. */
    fun scheduledIds(): Set<String>
}
