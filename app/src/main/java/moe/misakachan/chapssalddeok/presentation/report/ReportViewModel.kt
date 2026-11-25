package moe.misakachan.chapssalddeok.presentation.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.time.ZoneId
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import moe.misakachan.chapssalddeok.domain.error.AppError
import moe.misakachan.chapssalddeok.domain.interview.InterviewRepository
import moe.misakachan.chapssalddeok.domain.report.InterviewReport
import moe.misakachan.chapssalddeok.domain.report.ReportRepository
import moe.misakachan.chapssalddeok.domain.settings.SettingsRepository
import moe.misakachan.chapssalddeok.domain.user.UserRepository
import moe.misakachan.chapssalddeok.domain.user.shownName

/**
 * 한 면접의 리포트. 먼저 만들어 둔 리포트를 읽고, 없으면(`report_not_found`) 만든다. 불러오거나 만드는 동안은
 * [ReportPhase.Loading]이고, 실패하면 [ReportUiState.error]와 함께 Loading에 머문다.
 * AI 평가를 쓸 수 없는 오류(`ai_unavailable`, `ai_unconfigured`)면 [ReportUiState.canSkipEvaluation]이 켜져
 * [viewWithoutEvaluation]으로 말하기·태도 점수만의 리포트를 만들 수 있다.
 */
class ReportViewModel(
    private val sessionId: String,
    private val reports: ReportRepository,
    private val interviews: InterviewRepository,
    users: UserRepository,
    settings: SettingsRepository,
    private val zone: ZoneId = ZoneId.systemDefault(),
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        ReportUiState(
            pass = false, overallScore = 0, summary = "",
            phase = ReportPhase.Loading, loadingSkeleton = true,
            userName = users.profile.value?.shownName().orEmpty(),
            feedbackVisible = settings.feedbackVisible.value,
        ),
    )
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()
    private var job: Job? = null

    init {
        viewModelScope.launch { users.profile.collect { p -> _uiState.update { it.copy(userName = p?.shownName().orEmpty()) } } }
        viewModelScope.launch { settings.feedbackVisible.collect { v -> _uiState.update { it.copy(feedbackVisible = v) } } }
        load()
    }

    /** 처음 열기와 '다시 시도'. 이미 불러오는 중이면 무시한다. */
    fun load() = start(partial = false, readFirst = true)

    /** AI 내용 평가 없이 만든다(`partial=true`). */
    fun viewWithoutEvaluation() = start(partial = true, readFirst = false)

    private fun start(partial: Boolean, readFirst: Boolean) {
        if (job?.isActive == true) return
        _uiState.update { it.copy(phase = ReportPhase.Loading, loadingSkeleton = true, error = null, canSkipEvaluation = false) }
        job = viewModelScope.launch {
            val (result, jobRole) = coroutineScope {
                val role = async { interviews.get(sessionId).getOrNull()?.jobRole }
                val report = if (readFirst) {
                    val existing = reports.get(sessionId)
                    if ((existing.exceptionOrNull() as? AppError)?.kind == AppError.Kind.NOT_FOUND) reports.createOrGet(sessionId) else existing
                } else {
                    reports.createOrGet(sessionId, partial)
                }
                report to role.await()
            }
            result.fold(
                onSuccess = { report -> show(report, jobRole) },
                onFailure = { e ->
                    val error = e as? AppError
                    _uiState.update {
                        it.copy(
                            phase = ReportPhase.Loading, loadingSkeleton = false,
                            error = error?.message ?: AppError.UNKNOWN_MESSAGE,
                            canSkipEvaluation = error?.code in AI_CODES,
                        )
                    }
                },
            )
        }
    }

    private fun show(report: InterviewReport, jobRole: String?) {
        val mapped = report.toUiState(jobRole, zone)
        _uiState.update { mapped.copy(userName = it.userName, feedbackVisible = it.feedbackVisible) }
    }

    private companion object {
        val AI_CODES = setOf("ai_unavailable", "ai_unconfigured")
    }
}
