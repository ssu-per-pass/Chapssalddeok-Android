package moe.misakachan.chapssalddeok.data.phone

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import moe.misakachan.chapssalddeok.MainActivity
import moe.misakachan.chapssalddeok.R
import moe.misakachan.chapssalddeok.domain.settings.SettingsRepository
import org.koin.core.context.GlobalContext

/** 알람 인텐트와 알림 탭 인텐트가 함께 쓰는 상수. */
object ScheduleLinks {
    const val ACTION_ALARM = "moe.misakachan.chapssalddeok.PHONE_SCHEDULE_ALARM"

    /** 예약 id. 알람 브로드캐스트와 MainActivity를 여는 알림 인텐트 모두에 담긴다. */
    const val EXTRA_SCHEDULE_ID = "phone_schedule_id"
}

/** 예약 시각에 깨어나 알림을 띄운다. 설정에서 예약 알림을 껐거나 알림 권한이 없으면 아무것도 띄우지 않는다. */
class ScheduleAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getStringExtra(ScheduleLinks.EXTRA_SCHEDULE_ID) ?: return
        val koin = GlobalContext.getOrNull() ?: return
        koin.get<AndroidScheduleAlarms>().markFired(id)
        if (koin.get<SettingsRepository>().scheduleAlerts.value) ScheduleNotifier.show(context, id)
    }
}

/** 재부팅·앱 업데이트 뒤 기록해 둔 알람을 다시 건다. */
class ScheduleBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        GlobalContext.getOrNull()?.get<AndroidScheduleAlarms>()?.restoreAll()
    }
}

/** 전화면접 알림 채널과 알림. 누르면 [MainActivity]가 예약 id와 함께 열리고 앱이 면접을 시작한다. */
object ScheduleNotifier {
    private const val CHANNEL_ID = "phone_schedule"

    fun show(context: Context, scheduleId: String) {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(CHANNEL_ID, "전화면접 예약", NotificationManager.IMPORTANCE_HIGH))
        val open = Intent(context, MainActivity::class.java)
            .putExtra(ScheduleLinks.EXTRA_SCHEDULE_ID, scheduleId)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val pending = PendingIntent.getActivity(
            context, scheduleId.hashCode(), open, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_nav_phone)
            .setContentTitle("전화면접 시간이에요")
            .setContentText("눌러서 예약한 면접을 시작하세요.")
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()
        runCatching { manager.notify(scheduleId.hashCode(), notification) }
    }
}
