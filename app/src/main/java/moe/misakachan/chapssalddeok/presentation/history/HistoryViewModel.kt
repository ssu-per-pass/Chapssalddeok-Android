package moe.misakachan.chapssalddeok.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import moe.misakachan.chapssalddeok.domain.error.AppError
import moe.misakachan.chapssalddeok.domain.interview.HistoryItem
import moe.misakachan.chapssalddeok.domain.interview.InterviewMode
import moe.misakachan.chapssalddeok.domain.interview.InterviewRepository
import moe.misakachan.chapssalddeok.domain.interview.SessionStatus
import moe.misakachan.chapssalddeok.domain.report.Verdict
import moe.misakachan.chapssalddeok.domain.user.UserRepository
import moe.misakachan.chapssalddeok.domain.user.shownName

/**
 * 면접 기록(최신순). 화면이 다시 보일 때마다 [refresh]를 부른다. 실패하면 보던 목록은 그대로 두고 이유만 [HistoryUiState.error]에 둔다.
 * 서버는 영상·음성 여부와 면접 시간, 질문 수를 모르므로 방식은 모의면접·전화면접으로만 나누고 나머지는 비운다(화면에서 숨김).
 */
class HistoryViewModel(
    private val interviews: InterviewRepository,
    users: UserRepository,
    private val zone: ZoneId = ZoneId.systemDefault(),
) : ViewModel() {
    private val _uiState = MutableStateFlow(HistoryUiState(loading = true, userName = users.profile.value?.shownName().orEmpty()))
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            users.profile.collect { profile -> _uiState.update { it.copy(userName = profile?.shownName().orEmpty()) } }
        }
    }

    fun refresh() {
        _uiState.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            interviews.history(LIMIT).fold(
                onSuccess = { list -> _uiState.update { it.copy(entries = list.map(::toEntry), loading = false) } },
                onFailure = { e -> _uiState.update { it.copy(loading = false, error = (e as? AppError)?.message ?: AppError.UNKNOWN_MESSAGE) } },
            )
        }
    }

    private fun toEntry(item: HistoryItem): HistoryEntry {
        val at = item.createdAt.atZone(zone)
        return HistoryEntry(
            sessionId = item.sessionId,
            date = at.toLocalDate().toString(),
            jobRole = item.jobRole?.takeIf { it.isNotBlank() } ?: "직무 미지정",
            overallScore = item.overallScore,
            pass = item.verdict?.let { it == Verdict.PASS },
            media = if (item.mode == InterviewMode.PHONE) HistoryEntry.MEDIA_PHONE else HistoryEntry.MEDIA_MOCK,
            time = at.format(TIME),
            duration = null,
            questionCount = null,
            finished = item.status == SessionStatus.FINISHED,
        )
    }

    private companion object {
        const val LIMIT = 50
        val TIME: DateTimeFormatter = DateTimeFormatter.ofPattern("a h:mm", Locale.KOREAN)
    }
}
