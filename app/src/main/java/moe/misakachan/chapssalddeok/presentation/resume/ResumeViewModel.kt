package moe.misakachan.chapssalddeok.presentation.resume

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import moe.misakachan.chapssalddeok.domain.error.AppError
import moe.misakachan.chapssalddeok.domain.resume.MAX_RESUMES
import moe.misakachan.chapssalddeok.domain.resume.ResumeRepository
import moe.misakachan.chapssalddeok.domain.resume.ResumeSummary
import moe.misakachan.chapssalddeok.domain.user.UserRepository
import moe.misakachan.chapssalddeok.domain.user.shownName

/** 내 이력서 목록. 화면이 다시 보일 때마다 [refresh]를 부르고, 삭제는 서버에 반영한 뒤 목록에서 뺀다. */
class ResumeViewModel(
    private val resumes: ResumeRepository,
    users: UserRepository,
    private val zone: ZoneId = ZoneId.systemDefault(),
) : ViewModel() {
    private val _uiState = MutableStateFlow(ResumeUiState(loading = true, userName = users.profile.value?.shownName().orEmpty()))
    val uiState: StateFlow<ResumeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            users.profile.collect { profile -> _uiState.update { it.copy(userName = profile?.shownName().orEmpty()) } }
        }
    }

    /** 목록을 새로 불러온다(최신순). 실패하면 보던 목록은 그대로 두고 이유만 [ResumeUiState.error]에 둔다. */
    fun refresh() {
        _uiState.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            resumes.list().fold(
                onSuccess = { list ->
                    _uiState.update { it.copy(resumes = list.sortedByDescending(ResumeSummary::createdAt).map(::toItem), loading = false) }
                },
                onFailure = { e -> _uiState.update { it.copy(loading = false, error = messageOf(e)) } },
            )
        }
    }

    /** 올리기 화면으로 가도 되는지. 이미 [MAX_RESUMES]개면 false이고 이유를 [ResumeUiState.error]에 둔다. */
    fun requestUpload(): Boolean {
        if (_uiState.value.resumes.size >= MAX_RESUMES) {
            _uiState.update { it.copy(error = LIMIT_MESSAGE) }
            return false
        }
        _uiState.update { it.copy(error = null) }
        return true
    }

    fun delete(item: ResumeItem) {
        if (_uiState.value.deletingId != null) return
        _uiState.update { it.copy(deletingId = item.id, error = null) }
        viewModelScope.launch {
            resumes.delete(item.id).fold(
                onSuccess = { _uiState.update { s -> s.copy(resumes = s.resumes.filterNot { it.id == item.id }, deletingId = null) } },
                onFailure = { e -> _uiState.update { it.copy(deletingId = null, error = messageOf(e)) } },
            )
        }
    }

    private fun toItem(summary: ResumeSummary) = summary.toResumeItem(zone)

    private fun messageOf(e: Throwable) = (e as? AppError)?.message ?: AppError.UNKNOWN_MESSAGE

    companion object {
        const val LIMIT_MESSAGE = "이력서는 ${MAX_RESUMES}개까지 올릴 수 있어요. 안 쓰는 이력서를 삭제한 뒤 다시 올려 주세요."
        private val DATE: DateTimeFormatter = DateTimeFormatter.ofPattern("MM.dd")

        internal fun ResumeSummary.toResumeItem(zone: ZoneId) =
            ResumeItem(id, fileName, "${createdAt.atZone(zone).format(DATE)} 등록", jobRole.orEmpty())
    }
}
