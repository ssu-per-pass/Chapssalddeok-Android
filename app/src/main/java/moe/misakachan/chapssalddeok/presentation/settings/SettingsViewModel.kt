package moe.misakachan.chapssalddeok.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import moe.misakachan.chapssalddeok.domain.settings.SettingsRepository

/** 설정 화면 상태. */
data class SettingsUiState(
    val scheduleAlerts: Boolean = true,
    val reportAlerts: Boolean = true,
    val feedbackVisible: Boolean = true,
)

class SettingsViewModel(private val settings: SettingsRepository) : ViewModel() {
    val uiState: StateFlow<SettingsUiState> = combine(
        settings.scheduleAlerts, settings.reportAlerts, settings.feedbackVisible, ::SettingsUiState,
    ).stateIn(
        viewModelScope, SharingStarted.Eagerly,
        SettingsUiState(settings.scheduleAlerts.value, settings.reportAlerts.value, settings.feedbackVisible.value),
    )

    fun setScheduleAlerts(enabled: Boolean) = settings.setScheduleAlerts(enabled)
    fun setReportAlerts(enabled: Boolean) = settings.setReportAlerts(enabled)
    fun setFeedbackVisible(enabled: Boolean) = settings.setFeedbackVisible(enabled)
}
