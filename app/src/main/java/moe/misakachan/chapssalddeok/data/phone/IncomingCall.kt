package moe.misakachan.chapssalddeok.data.phone

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import moe.misakachan.chapssalddeok.MainActivity
import moe.misakachan.chapssalddeok.R
import moe.misakachan.chapssalddeok.presentation.phone.IncomingCallActivity

/**
 * 전화면접이 걸려 오는 동작. 진짜 전화처럼 보이도록 다음을 한다.
 * - 벨소리 채널의 높은 중요도 알림을 띄운다. 벨소리는 끝없이 반복되고([Notification.FLAG_INSISTENT]) 진동도 함께 울린다.
 * - 잠금 화면이어도 [IncomingCallActivity]가 전체 화면으로 뜬다(전체 화면 알림).
 * - [RING_MILLIS] 동안 받지 않으면 벨이 멈추고 '부재중 전화' 알림이 남는다. 예약은 서버에 그대로 남아 있어 그 알림으로도 시작할 수 있다.
 */
object IncomingCall {
    const val ACTION_DECLINE = "moe.misakachan.chapssalddeok.PHONE_CALL_DECLINE"
    const val ACTION_MISSED = "moe.misakachan.chapssalddeok.PHONE_CALL_MISSED"

    /** 벨이 울리는 시간. */
    const val RING_MILLIS = 45_000L

    /** 벨소리 알림 채널. 소리 설정은 만든 뒤 바꿀 수 없어서 이름을 바꿔 새로 만든다. */
    const val CHANNEL_ID = "phone_call_ring"
    const val MISSED_CHANNEL_ID = "phone_call_missed"

    private const val TAG = "IncomingCall"

    private val VIBRATION = longArrayOf(0, 900, 700, 900, 700)

    fun notificationId(scheduleId: String) = scheduleId.hashCode()

    private fun missedNotificationId(scheduleId: String) = scheduleId.hashCode() xor 0x5A5A

    /** 전화를 건다. 알림이 꺼져 있으면 아무것도 보이지 않는다(그 경우를 막으려고 앱이 처음에 권한을 안내한다). */
    fun ring(context: Context, scheduleId: String) {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            Log.w(TAG, "알림이 꺼져 있어 전화를 걸 수 없어요: $scheduleId")
            return
        }
        val manager = context.getSystemService(NotificationManager::class.java)
        ensureChannels(context, manager)

        val screen = PendingIntent.getActivity(
            context, scheduleId.hashCode(),
            Intent(context, IncomingCallActivity::class.java)
                .putExtra(ScheduleLinks.EXTRA_SCHEDULE_ID, scheduleId)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val decline = PendingIntent.getBroadcast(
            context, scheduleId.hashCode(),
            Intent(context, CallActionReceiver::class.java).setAction(ACTION_DECLINE).putExtra(ScheduleLinks.EXTRA_SCHEDULE_ID, scheduleId),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val answer = PendingIntent.getActivity(
            context, scheduleId.hashCode(), answerIntent(context, scheduleId),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_call)
            .setContentTitle("찹쌀떡 면접관")
            .setContentText("전화면접이 걸려 왔어요")
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setTimeoutAfter(RING_MILLIS)
            .setFullScreenIntent(screen, true)
            .setContentIntent(screen)
            .addAction(0, "거절", decline)
            .addAction(0, "받기", answer)
            .build()
            .also { it.flags = it.flags or Notification.FLAG_INSISTENT }
        runCatching { manager.notify(notificationId(scheduleId), notification) }.onFailure { Log.w(TAG, "전화 알림을 띄우지 못했어요", it) }
        Log.i(TAG, "전화 알림을 보냈어요: $scheduleId")
        scheduleMissed(context, scheduleId)
    }

    /** 받았거나 거절했다: 벨과 알림을 끄고 부재중 처리 알람을 지운다. */
    fun dismiss(context: Context, scheduleId: String) {
        context.getSystemService(NotificationManager::class.java).cancel(notificationId(scheduleId))
        context.getSystemService(AlarmManager::class.java).cancel(missedIntent(context, scheduleId))
    }

    /** 끝까지 받지 않았다: 벨을 끄고 '부재중 전화' 알림을 남긴다. */
    fun missed(context: Context, scheduleId: String) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.cancel(notificationId(scheduleId))
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return
        ensureChannels(context, manager)
        val open = PendingIntent.getActivity(
            context, scheduleId.hashCode(), answerIntent(context, scheduleId),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val notification = NotificationCompat.Builder(context, MISSED_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_call)
            .setContentTitle("부재중 전화")
            .setContentText("찹쌀떡 면접관의 전화를 놓쳤어요. 눌러서 면접을 시작하세요.")
            .setCategory(NotificationCompat.CATEGORY_MISSED_CALL)
            .setAutoCancel(true)
            .setContentIntent(open)
            .build()
        runCatching { manager.notify(missedNotificationId(scheduleId), notification) }.onFailure { Log.w(TAG, "부재중 알림을 띄우지 못했어요", it) }
    }

    /** 받기: 앱을 열어 면접을 시작한다. 앱이 열리면서 울리던 알림을 끈다. */
    fun answerIntent(context: Context, scheduleId: String): Intent =
        Intent(context, MainActivity::class.java)
            .putExtra(ScheduleLinks.EXTRA_SCHEDULE_ID, scheduleId)
            .putExtra(ScheduleLinks.EXTRA_ANSWERED, true)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)

    private fun scheduleMissed(context: Context, scheduleId: String) {
        // 정확도보다 확실히 울리는 것이 중요하지 않은 정리용 알람이라 일반 알람을 쓴다.
        context.getSystemService(AlarmManager::class.java).setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + RING_MILLIS, missedIntent(context, scheduleId),
        )
    }

    private fun missedIntent(context: Context, scheduleId: String): PendingIntent = PendingIntent.getBroadcast(
        context, scheduleId.hashCode(),
        Intent(context, CallActionReceiver::class.java)
            .setAction(ACTION_MISSED)
            .setData(Uri.parse("chapssalddeok://phone-call-missed/$scheduleId"))
            .putExtra(ScheduleLinks.EXTRA_SCHEDULE_ID, scheduleId),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    private fun ensureChannels(context: Context, manager: NotificationManager) {
        val ringtone = RingtoneManager.getActualDefaultRingtoneUri(context, RingtoneManager.TYPE_RINGTONE)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        val audio = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "전화면접 벨소리", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "예약한 시각에 전화처럼 울려요"
                setSound(ringtone, audio)
                enableVibration(true)
                vibrationPattern = VIBRATION
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                setShowBadge(false)
            },
        )
        manager.createNotificationChannel(
            NotificationChannel(MISSED_CHANNEL_ID, "부재중 전화", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "받지 못한 전화면접"
            },
        )
    }
}
