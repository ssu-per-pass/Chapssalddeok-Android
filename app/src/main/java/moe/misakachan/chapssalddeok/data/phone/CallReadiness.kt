package moe.misakachan.chapssalddeok.data.phone

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat

/**
 * 전화면접이 제대로 울리려면 필요한 기기 설정.
 * [required]가 true인 항목이 꺼져 있으면 전화가 오지 않거나 잠금 화면에 안 뜬다. false인 항목은 켜 두면 더 확실하다.
 */
enum class CallRequirement(val required: Boolean) {
    /** 알림(안드로이드 13+ 권한 포함)과 벨소리 채널이 꺼져 있지 않을 것. */
    NOTIFICATIONS(true),

    /** 잠금 화면·다른 앱 위로 전화 화면이 전체 화면으로 뜰 수 있을 것(안드로이드 14+에서 사용자가 켜야 할 수 있다). */
    FULL_SCREEN(true),

    /** 배터리 최적화에서 제외되어 앱이 절전 중에도 깨어날 수 있을 것. */
    BATTERY(false),
}

/** 전화면접 설정 상태를 읽고, 각 항목을 켜는 시스템 설정 화면을 알려 준다. 처음 안내를 보여 줬는지도 기억한다. */
class CallReadiness(private val context: Context, private val prefs: SharedPreferences) {
    fun isGranted(requirement: CallRequirement): Boolean = when (requirement) {
        CallRequirement.NOTIFICATIONS -> notificationsOn()
        CallRequirement.FULL_SCREEN -> Build.VERSION.SDK_INT < 34 ||
            context.getSystemService(NotificationManager::class.java).canUseFullScreenIntent()
        CallRequirement.BATTERY -> context.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(context.packageName)
    }

    /** 꺼져 있는 항목(선택 항목 포함). */
    fun missing(): List<CallRequirement> = CallRequirement.entries.filterNot(::isGranted)

    /** 꺼져 있는 필수 항목. 비어 있어야 전화가 확실히 온다. */
    fun missingRequired(): List<CallRequirement> = missing().filter { it.required }

    /** 항목을 켜는 시스템 설정 화면. */
    fun settingsIntent(requirement: CallRequirement): Intent {
        val appUri = Uri.fromParts("package", context.packageName, null)
        val intent = when (requirement) {
            CallRequirement.NOTIFICATIONS ->
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            CallRequirement.FULL_SCREEN ->
                if (Build.VERSION.SDK_INT >= 34) Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, appUri)
                else Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, appUri)
            CallRequirement.BATTERY ->
                Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, appUri)
        }
        return intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    /** 처음 시작할 때 설정 안내를 이미 한 번 보여 줬는가. */
    fun introShown(): Boolean = prefs.getBoolean(KEY_INTRO_SHOWN, false)

    fun markIntroShown() = prefs.edit().putBoolean(KEY_INTRO_SHOWN, true).apply()

    private fun notificationsOn(): Boolean {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false
        // 사용자가 벨소리 채널만 끈 경우도 전화가 안 울린다.
        val channel = context.getSystemService(NotificationManager::class.java).getNotificationChannel(IncomingCall.CHANNEL_ID)
        return channel == null || channel.importance != NotificationManager.IMPORTANCE_NONE
    }

    companion object {
        const val FILE_NAME = "call_readiness"
        private const val KEY_INTRO_SHOWN = "intro_shown"
    }
}
