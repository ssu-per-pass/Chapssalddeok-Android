package moe.misakachan.chapssalddeok.data.phone

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.util.Log
import moe.misakachan.chapssalddeok.MainActivity
import moe.misakachan.chapssalddeok.domain.phone.ScheduleAlarms
import java.time.Instant

/**
 * [AlarmManager]로 예약 시각에 [ScheduleAlarmReceiver]를 깨우는 [ScheduleAlarms].
 * `setAlarmClock`(시계 알람)을 쓴다. 정확한 시각에 울리고, 절전(Doze)·앱 대기 상태에서도 늦지 않으며, 별도의
 * 정확한 알람 권한이 필요 없다. 대신 알람이 걸려 있는 동안 상태 표시줄에 알람 아이콘이 보인다.
 * 등록한 예약 id와 시각은 SharedPreferences에 남겨, 서버 목록과 비교하거나 재부팅 뒤 [restoreAll]로 다시 건다.
 */
class AndroidScheduleAlarms(
    private val context: Context,
    private val prefs: SharedPreferences,
) : ScheduleAlarms {
    private val manager = context.getSystemService(AlarmManager::class.java)

    @Synchronized
    override fun schedule(id: String, at: Instant) {
        set(id, at.toEpochMilli())
        save(read() + (id to at.toEpochMilli()))
    }

    @Synchronized
    override fun cancel(id: String) {
        manager.cancel(pendingIntent(id))
        save(read() - id)
    }

    @Synchronized
    override fun scheduledIds(): Set<String> = read().keys

    /** 알람이 울렸다: 시스템 알람은 이미 소진되었으니 기록만 지운다. */
    @Synchronized
    fun markFired(id: String) = save(read() - id)

    /** 재부팅·앱 업데이트 뒤: 기록해 둔 예약 중 아직 안 지난 것을 다시 건다. 지난 것은 기록에서 지운다. */
    @Synchronized
    fun restoreAll(nowMillis: Long = System.currentTimeMillis()) {
        val upcoming = read().filter { it.value > nowMillis }
        upcoming.forEach { (id, at) -> set(id, at) }
        save(upcoming)
    }

    private fun set(id: String, millis: Long) {
        val show = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        try {
            manager.setAlarmClock(AlarmManager.AlarmClockInfo(millis, show), pendingIntent(id))
        } catch (e: SecurityException) {
            // 정확한 알람 권한을 못 받은 기기에서도 앱이 죽지 않게, 늦을 수 있는 일반 알람으로 대신한다.
            Log.w("ScheduleAlarms", "정확한 알람 권한이 없어 일반 알람으로 걸어요", e)
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pendingIntent(id))
        }
    }

    private fun pendingIntent(id: String): PendingIntent {
        val intent = Intent(context, ScheduleAlarmReceiver::class.java)
            .setAction(ScheduleLinks.ACTION_ALARM)
            .setData(Uri.parse("chapssalddeok://phone-schedule/$id"))
            .putExtra(ScheduleLinks.EXTRA_SCHEDULE_ID, id)
        return PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    private fun read(): Map<String, Long> =
        prefs.getStringSet(KEY, emptySet()).orEmpty().mapNotNull { entry ->
            entry.substringAfter('|', "").toLongOrNull()?.let { entry.substringBefore('|') to it }
        }.toMap()

    private fun save(entries: Map<String, Long>) {
        prefs.edit().putStringSet(KEY, entries.map { "${it.key}|${it.value}" }.toSet()).apply()
    }

    companion object {
        const val FILE_NAME = "schedule_alarms"
        private const val KEY = "entries"
    }
}
