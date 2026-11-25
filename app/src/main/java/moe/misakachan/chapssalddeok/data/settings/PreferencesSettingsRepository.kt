package moe.misakachan.chapssalddeok.data.settings

import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import moe.misakachan.chapssalddeok.domain.settings.SettingsRepository

/** [SharedPreferences]에 저장하는 [SettingsRepository]. */
class PreferencesSettingsRepository(private val prefs: SharedPreferences) : SettingsRepository {
    private val _scheduleAlerts = MutableStateFlow(prefs.getBoolean(SCHEDULE_ALERTS, true))
    private val _reportAlerts = MutableStateFlow(prefs.getBoolean(REPORT_ALERTS, true))
    private val _feedbackVisible = MutableStateFlow(prefs.getBoolean(FEEDBACK_VISIBLE, true))

    override val scheduleAlerts: StateFlow<Boolean> = _scheduleAlerts.asStateFlow()
    override val reportAlerts: StateFlow<Boolean> = _reportAlerts.asStateFlow()
    override val feedbackVisible: StateFlow<Boolean> = _feedbackVisible.asStateFlow()

    override fun setScheduleAlerts(enabled: Boolean) = save(SCHEDULE_ALERTS, enabled, _scheduleAlerts)
    override fun setReportAlerts(enabled: Boolean) = save(REPORT_ALERTS, enabled, _reportAlerts)
    override fun setFeedbackVisible(enabled: Boolean) = save(FEEDBACK_VISIBLE, enabled, _feedbackVisible)

    private fun save(key: String, enabled: Boolean, flow: MutableStateFlow<Boolean>) {
        prefs.edit().putBoolean(key, enabled).apply()
        flow.value = enabled
    }

    companion object {
        const val FILE_NAME = "settings"
        private const val SCHEDULE_ALERTS = "schedule_alerts"
        private const val REPORT_ALERTS = "report_alerts"
        private const val FEEDBACK_VISIBLE = "feedback_visible"
    }
}
