package moe.misakachan.chapssalddeok

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import moe.misakachan.chapssalddeok.data.phone.IncomingCall
import moe.misakachan.chapssalddeok.data.phone.ScheduleLinks
import moe.misakachan.chapssalddeok.presentation.navigation.AppNavHost
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

class MainActivity : ComponentActivity() {
    /** 예약 알림을 눌러 들어온 예약 id. 화면이 처리하면 비운다. 회전 등으로 다시 만들어질 때는 인텐트를 다시 읽지 않는다. */
    private var pendingScheduleId by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) pendingScheduleId = scheduleIdOf(intent)
        setContent {
            ChapssalddeokTheme {
                AppNavHost(
                    initialFrame = if (BuildConfig.DEBUG) intent.getStringExtra("sample_frame") else null,
                    pendingScheduleId = pendingScheduleId,
                    onPendingScheduleHandled = { pendingScheduleId = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        scheduleIdOf(intent)?.let { pendingScheduleId = it }
    }

    /** 알림이나 전화 화면에서 들어온 예약 id. '받기'로 들어왔으면 울리던 전화 알림을 끈다. */
    private fun scheduleIdOf(intent: Intent?): String? {
        val id = intent?.getStringExtra(ScheduleLinks.EXTRA_SCHEDULE_ID)?.takeIf { it.isNotBlank() } ?: return null
        if (intent.getBooleanExtra(ScheduleLinks.EXTRA_ANSWERED, false)) IncomingCall.dismiss(this, id)
        return id
    }
}
