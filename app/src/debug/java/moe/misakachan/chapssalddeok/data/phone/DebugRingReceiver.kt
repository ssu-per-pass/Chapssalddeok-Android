package moe.misakachan.chapssalddeok.data.phone

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** 디버그 빌드 전용. 예약·알람 없이 전화 벨을 바로 울려서 전화 화면과 벨소리를 확인한다. */
class DebugRingReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        IncomingCall.ring(context, intent.getStringExtra(ScheduleLinks.EXTRA_SCHEDULE_ID) ?: "debug-call")
    }
}
