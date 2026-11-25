package moe.misakachan.chapssalddeok.domain.settings

import kotlinx.coroutines.flow.StateFlow

/** 기기에만 저장하는 앱 설정. 값을 바꾸면 곧바로 저장되고 [StateFlow]로 알려 준다. */
interface SettingsRepository {
    /** 예약한 전화면접 알림. 기본 켜짐. */
    val scheduleAlerts: StateFlow<Boolean>

    /** 리포트 완료 알림. 기본 켜짐. */
    val reportAlerts: StateFlow<Boolean>

    /** 연습 중 피드백(리포트의 평가·제안) 표시. 기본 켜짐. */
    val feedbackVisible: StateFlow<Boolean>

    fun setScheduleAlerts(enabled: Boolean)

    fun setReportAlerts(enabled: Boolean)

    fun setFeedbackVisible(enabled: Boolean)
}
