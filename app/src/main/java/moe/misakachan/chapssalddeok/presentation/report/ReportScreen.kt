package moe.misakachan.chapssalddeok.presentation.report

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import moe.misakachan.chapssalddeok.ui.component.AppTone
import moe.misakachan.chapssalddeok.ui.component.layout.AppNavDestination
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

/** 질문별 피드백 한 줄(번호·제목·상태 배지)과 눌렀을 때 보여줄 내용. */
data class ReportQuestion(
    val number: Int,
    val title: String,
    val badge: String,
    val badgeTone: AppTone = AppTone.Success,
    val answerQuote: String? = null,
    val strength: String? = null,
    val improvement: String? = null,
    val prompt: String = title,
    /** 0은 기본 질문, 1~2는 꼬리질문. */
    val depth: Int = 0,
)

/** 서버 리포트 응답(docs/api.md)을 화면용으로 옮긴 모양. 값이 없는 지표는 목록에서 빠진다. */
data class ReportUiState(
    val pass: Boolean,
    val overallScore: Int,
    val summary: String,
    val strengths: List<String> = emptyList(),
    val improvements: List<String> = emptyList(),
    val speechMetrics: List<Pair<String, String>> = emptyList(),
    val ncsScores: List<Pair<String, Int>> = emptyList(),
    val contentEvaluated: Boolean = true,
    val meta: String = "",
    val questions: List<ReportQuestion> = emptyList(),
    val nextGoal: String? = null,
    val userName: String = "",
    val phase: ReportPhase = ReportPhase.Summary,
    val loadingSkeleton: Boolean = false,
    val feedbackVisible: Boolean = true,
    /** 서버가 정한 판정 이름(찹쌀떡·미역국). */
    val verdictLabel: String = if (pass) "찹쌀떡" else "미역국",
    /** 리포트를 만들지 못했을 때의 이유(한국어). [phase]가 [ReportPhase.Loading]일 때만 쓴다. */
    val error: String? = null,
    /** 오류가 AI 평가 문제라서 '평가 없이 보기'를 함께 보여 줄지. */
    val canSkipEvaluation: Boolean = false,
    /** 처음 선택해 둘 질문의 위치. */
    val initialQuestion: Int = 0,
)

data class ReportActions(
    val onNavigate: (AppNavDestination) -> Unit = {},
    val onRetryQuestion: (ReportQuestion) -> Unit = {},
    val onRetry: () -> Unit = {},
    val onViewWithoutEvaluation: () -> Unit = {},
)

/**
 * 리포트 화면과 [ReportViewModel]을 잇는다. [userName]은 서버 프로필 전에 쓸 대체 이름이 반영된 값이고,
 * 비어 있으면 ViewModel이 가진 이름을 쓴다.
 */
@Composable
fun ReportRoute(
    sessionId: String,
    userName: String = "",
    actions: ReportActions = ReportActions(),
    viewModel: ReportViewModel = koinViewModel(parameters = { parametersOf(sessionId) }),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ReportScreen(
        if (userName.isNotBlank()) state.copy(userName = userName) else state,
        actions.copy(onRetry = viewModel::load, onViewWithoutEvaluation = viewModel::viewWithoutEvaluation),
    )
}

/** 화면 종류에 맞는 리포트 화면을 고른다. 태블릿·폰은 파일이 따로이고 같은 상태와 동작을 받는다. */
@Composable
fun ReportScreen(state: ReportUiState, actions: ReportActions = ReportActions()) {
    ReportExperience(state, actions)
}

// 프리뷰·디버그(FigmaStates) 전용 예시 데이터. 운영 경로에서는 쓰지 않는다.
internal val sampleReportState = ReportUiState(
    pass = true,
    overallScore = 77,
    summary = "경험은 잘 드러났어요. 이제 '내 역할'을 더 구체적으로.",
    strengths = listOf("구체적인 사례를 들어 설명했어요.", "문제 해결을 위한 협업과 테스트 과정을 언급했어요."),
    improvements = listOf("'팀'의 행동에서 한 걸음 더 나아가, 본인이 내린 결정과 결과를 말해보세요."),
    speechMetrics = listOf(
        "평균 답변 시간" to "1:24분:초", "말 속도" to "108어절/분", "간투사" to "7회", "반복 표현" to "9회",
        "정면 응시" to "76%", "자세 안정" to "84%",
    ),
    ncsScores = listOf("의사소통능력" to 80, "문제해결능력" to 75),
    meta = "5번째 연습 · 2026.10.25 · 안드로이드 개발 · 영상 면접 10분 24초",
    questions = listOf(
        ReportQuestion(1, "자기소개", "완벽해요"),
        ReportQuestion(
            2, "어려웠던 문제와 해결 과정", "보완해봐요", AppTone.Error,
            answerQuote = "팀원들과 논의해서 구조를 바꿨고, 테스트하면서 문제를 해결했습니다.",
            strength = "문제 해결을 위한 협업과 테스트 과정을 언급했어요.",
            improvement = "'팀'의 행동에서 한 걸음 더 나아가, 본인이 내린 결정과 결과를 말해보세요.",
            prompt = "앱 개발 과정에서 가장 어려웠던 문제는 무엇이고, 어떻게 해결했나요?",
        ),
        ReportQuestion(3, "팀원과 의견을 조율한 경험", "좋아요", AppTone.Warning),
        ReportQuestion(4, "기술 선택의 이유", "좋아요", AppTone.Warning),
        ReportQuestion(5, "입사 후 기여하고 싶은 점", "완벽해요"),
    ),
    nextGoal = "내 결정 → 실행 → 결과로 답하기",
    userName = "건우",
    initialQuestion = 1,
)

internal val failReportState = sampleReportState.copy(pass = false, overallScore = 41, summary = "말버릇이 많아서 내용이 묻혔어요. 천천히 정리해서 답해보세요.")
