package moe.misakachan.chapssalddeok.data.phone

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import moe.misakachan.chapssalddeok.domain.settings.SettingsRepository
import org.koin.core.context.GlobalContext

/** 알람 인텐트와 전화 화면·알림 인텐트가 함께 쓰는 상수. */
object ScheduleLinks {
    const val ACTION_ALARM = "moe.misakachan.chapssalddeok.PHONE_SCHEDULE_ALARM"

    /** 예약 id. 알람 브로드캐스트와 MainActivity를 여는 인텐트 모두에 담긴다. */
    const val EXTRA_SCHEDULE_ID = "phone_schedule_id"

    /** MainActivity를 열 때 '받기'를 눌러서 왔다는 표시. 있으면 울리던 전화 알림을 끈다. */
    const val EXTRA_ANSWERED = "phone_call_answered"
}

/** 예약 시각에 깨어나 전화를 건다(전체 화면 알림 + 벨소리). 설정에서 예약 알림을 껐으면 아무것도 하지 않는다. */
class ScheduleAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getStringExtra(ScheduleLinks.EXTRA_SCHEDULE_ID) ?: return
        android.util.Log.i("IncomingCall", "예약 알람이 울렸어요: $id")
        val koin = GlobalContext.getOrNull() ?: return
        koin.get<AndroidScheduleAlarms>().markFired(id)
        if (koin.get<SettingsRepository>().scheduleAlerts.value) IncomingCall.ring(context, id)
    }
}

/** 전화 알림의 '거절'과 받지 않아서 생기는 '부재중' 처리. */
class CallActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getStringExtra(ScheduleLinks.EXTRA_SCHEDULE_ID) ?: return
        when (intent.action) {
            IncomingCall.ACTION_DECLINE -> IncomingCall.dismiss(context, id)
            IncomingCall.ACTION_MISSED -> IncomingCall.missed(context, id)
        }
    }
}

/** 재부팅·앱 업데이트 뒤 기록해 둔 알람을 다시 건다. */
class ScheduleBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        GlobalContext.getOrNull()?.get<AndroidScheduleAlarms>()?.restoreAll()
    }
}
