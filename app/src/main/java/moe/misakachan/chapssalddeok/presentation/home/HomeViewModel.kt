package moe.misakachan.chapssalddeok.presentation.home

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import moe.misakachan.chapssalddeok.domain.home.WelcomeRepository

/** 지난 연습에서 보여주는 지표 한 칸. */
data class HomeMetric(val label: String, val value: String, val unit: String? = null, val delta: String? = null, val caption: String? = null)

/** 홈의 '내 이력서' 카드. 이력서가 없으면 null. */
data class HomeResume(val fileName: String, val meta: String, val tags: List<String> = emptyList(), val note: String? = null)

/** 홈의 '지난 연습' 카드. 연습한 적이 없으면 null. */
data class HomePractice(val subtitle: String, val metrics: List<HomeMetric>, val tip: String? = null, val tipDetail: String? = null)

/** 홈의 '다가오는 전화면접' 카드. 예약이 없으면 null. */
data class HomeCall(val month: String, val day: String, val time: String, val detail: String)

/**
 * 홈 화면 상태. 이력서·지난 연습·예약은 서버(`/resumes`, `/interviews`, `/phone-schedules`)에서 채우고,
 * 비어 있으면 해당 카드가 빈 안내로 보인다.
 */
data class HomeUiState(
    val welcomeMessage: String,
    val userName: String = "",
    val resume: HomeResume? = null,
    val practice: HomePractice? = null,
    val nextCall: HomeCall? = null,
)

class HomeViewModel(repository: WelcomeRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState(repository.welcomeMessage()))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
}
