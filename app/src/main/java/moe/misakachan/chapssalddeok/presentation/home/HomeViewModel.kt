package moe.misakachan.chapssalddeok.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import moe.misakachan.chapssalddeok.domain.error.AppError
import moe.misakachan.chapssalddeok.domain.interview.HistoryItem
import moe.misakachan.chapssalddeok.domain.interview.InterviewRepository
import moe.misakachan.chapssalddeok.domain.interview.SessionStatus
import moe.misakachan.chapssalddeok.domain.phone.PhoneSchedule
import moe.misakachan.chapssalddeok.domain.phone.PhoneScheduleRepository
import moe.misakachan.chapssalddeok.domain.phone.ScheduleStatus
import moe.misakachan.chapssalddeok.domain.resume.ResumeRepository
import moe.misakachan.chapssalddeok.domain.resume.ResumeSummary
import moe.misakachan.chapssalddeok.domain.user.UserRepository
import moe.misakachan.chapssalddeok.domain.user.shownName
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** 지난 연습에서 보여주는 지표 한 칸. */
data class HomeMetric(val label: String, val value: String, val unit: String? = null, val delta: String? = null, val caption: String? = null)

/** 홈의 '내 이력서' 카드. 이력서가 없으면 null. */
data class HomeResume(val fileName: String, val meta: String, val tags: List<String> = emptyList(), val note: String? = null)

/** 홈의 '지난 연습' 카드. 연습한 적이 없으면 null. [sessionId]는 리포트를 열 때 쓴다. */
data class HomePractice(
    val subtitle: String,
    val metrics: List<HomeMetric>,
    val tip: String? = null,
    val tipDetail: String? = null,
    val sessionId: String = "",
)

/** 홈의 '다가오는 전화면접' 카드. 예약이 없으면 null. */
data class HomeCall(val month: String, val day: String, val time: String, val detail: String)

/**
 * 홈 화면 상태. 이름·이력서·지난 연습·예약은 서버에서 채우고, 비어 있으면 해당 카드가 빈 안내로 보인다.
 * [loading]은 불러오는 중, [error]는 마지막 불러오기에서 실패한 이유(한국어)다.
 */
data class HomeUiState(
    val welcomeMessage: String = WELCOME_MESSAGE,
    val userName: String = "",
    val resume: HomeResume? = null,
    val practice: HomePractice? = null,
    val nextCall: HomeCall? = null,
    val loading: Boolean = false,
    val error: String? = null,
) {
    companion object {
        const val WELCOME_MESSAGE = "내 이력서로 연습하고, 어제보다 선명하게 답해보세요."
    }
}

/** 홈에 보일 내용을 프로필·이력서·면접 기록·전화면접 예약에서 모은다. 화면이 다시 보일 때마다 [refresh]를 부른다. */
class HomeViewModel(
    private val users: UserRepository,
    private val resumes: ResumeRepository,
    private val interviews: InterviewRepository,
    private val phones: PhoneScheduleRepository,
    private val zone: ZoneId = ZoneId.systemDefault(),
    private val now: () -> Instant = Instant::now,
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState(loading = true, userName = users.profile.value?.shownName().orEmpty()))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            users.profile.collect { profile -> _uiState.update { it.copy(userName = profile?.shownName().orEmpty()) } }
        }
    }

    /** 네 가지를 함께 불러온다. 일부만 실패해도 성공한 카드는 채우고, 실패 이유 하나를 [HomeUiState.error]에 둔다. */
    fun refresh() {
        _uiState.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            val loaded = coroutineScope {
                val me = async { users.me() }
                val resumeList = async { resumes.list() }
                val history = async { interviews.history() }
                val schedules = async { phones.list(ScheduleStatus.SCHEDULED) }
                Loaded(me.await(), resumeList.await(), history.await(), schedules.await())
            }
            _uiState.update { state ->
                state.copy(
                    resume = loaded.resumes.fold({ it.firstOrNull()?.toHome() }, { state.resume }),
                    practice = loaded.history.fold({ list -> list.firstOrNull { it.status == SessionStatus.FINISHED }?.toHome() }, { state.practice }),
                    nextCall = loaded.schedules.fold({ list -> list.firstOrNull { it.status == ScheduleStatus.SCHEDULED }?.toHome() }, { state.nextCall }),
                    loading = false,
                    error = listOf(loaded.me, loaded.resumes, loaded.history, loaded.schedules)
                        .firstNotNullOfOrNull { it.exceptionOrNull() }
                        ?.let { (it as? AppError)?.message ?: AppError.UNKNOWN_MESSAGE },
                )
            }
        }
    }

    private class Loaded(
        val me: Result<*>,
        val resumes: Result<List<ResumeSummary>>,
        val history: Result<List<HistoryItem>>,
        val schedules: Result<List<PhoneSchedule>>,
    )

    private fun ResumeSummary.toHome() = HomeResume(
        fileName = fileName,
        meta = "${createdAt.atZone(zone).format(DATE)} 등록",
        tags = listOfNotNull(jobRole?.takeIf { it.isNotBlank() }),
        note = "이 이력서의 프로젝트와 경험으로 질문해요.",
    )

    private fun HistoryItem.toHome() = HomePractice(
        subtitle = listOfNotNull(createdAt.atZone(zone).format(DATE), jobRole?.takeIf { it.isNotBlank() }, overallScore?.let { "${it}점" })
            .joinToString(" · "),
        metrics = listOfNotNull(
            overallScore?.let { HomeMetric("종합 점수", it.toString(), "점") },
            metrics["score_content"]?.let { HomeMetric("내용", Math.round(it).toString(), "점") },
            metrics["score_speech"]?.let { HomeMetric("전달력", Math.round(it).toString(), "점") },
        ),
        sessionId = sessionId,
    )

    private fun PhoneSchedule.toHome(): HomeCall {
        val at = scheduledAt.atZone(zone)
        val today = now().atZone(zone).toLocalDate()
        val dayLabel = when (at.toLocalDate()) {
            today -> "오늘 "
            today.plusDays(1) -> "내일 "
            else -> ""
        }
        return HomeCall(
            month = "${at.monthValue}월",
            day = at.dayOfMonth.toString(),
            time = dayLabel + at.format(TIME),
            detail = listOfNotNull(jobRole?.takeIf { it.isNotBlank() }, "전화면접").joinToString(" · "),
        )
    }

    private companion object {
        val DATE: DateTimeFormatter = DateTimeFormatter.ofPattern("MM.dd")
        val TIME: DateTimeFormatter = DateTimeFormatter.ofPattern("a h:mm", Locale.KOREAN)
    }
}
