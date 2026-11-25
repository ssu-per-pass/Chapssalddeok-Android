package moe.misakachan.chapssalddeok.presentation.interview

import androidx.compose.runtime.Composable
import moe.misakachan.chapssalddeok.presentation.resume.ResumeItem
import moe.misakachan.chapssalddeok.ui.component.AppDropdownOption
import moe.misakachan.chapssalddeok.ui.component.AppIcons
import moe.misakachan.chapssalddeok.ui.component.layout.AppNavDestination
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

/** 진행 모드. 실전은 음성 질문만, 연습은 글씨 질문·시간 표시·일시정지를 쓴다. */
enum class InterviewModeOption { REAL, PRACTICE }

/** 면접 방식. 영상 면접은 카메라(자세·시선 분석)를 쓴다. */
enum class InterviewMedia { VIDEO, VOICE }

/** 진행 시간 선택지와 그에 맞는 기본 질문 수. */
enum class InterviewLength(val minutes: Int, val questions: Int) {
    SHORT(5, 3),
    MEDIUM(10, 5),
    LONG(15, 7),
}

/** 환경 점검 결과. 카메라·마이크 상태는 기기 권한과 입력에서 채운다. */
data class EnvironmentCheck(
    val cameraReady: Boolean = false,
    val cameraError: String? = null,
    val micLevel: Float = 0f,
    val micDetected: Boolean = false,
    val notice: String? = null,
)

data class InterviewSetupUiState(
    val resumes: List<ResumeItem> = emptyList(),
    val selectedResumeId: String? = null,
    val jobRole: String = "",
    val mode: InterviewModeOption = InterviewModeOption.PRACTICE,
    val media: InterviewMedia = InterviewMedia.VIDEO,
    val length: InterviewLength = InterviewLength.MEDIUM,
    val followUp: Boolean = true,
    val showInterviewer: Boolean = false,
    val interviewerFace: String = "기본 면접관",
    val environment: EnvironmentCheck = EnvironmentCheck(),
    val userName: String = "",
    /** 면접을 서버에 만드는 중. */
    val starting: Boolean = false,
    /** 마지막 시작 실패 이유(한국어). */
    val error: String? = null,
    /** 면접이 만들어졌을 때의 세션 id. 화면이 이동한 뒤 ViewModel에서 비운다. */
    val startedSessionId: String? = null,
) {
    val canStart: Boolean get() = !starting && selectedResumeId != null && jobRole.isNotBlank() && environment.micDetected && (media == InterviewMedia.VOICE || environment.cameraReady && environment.cameraError == null)
    val selectedResume: ResumeItem? get() = resumes.firstOrNull { it.id == selectedResumeId }
}

data class InterviewSetupActions(
    val onSelectResume: (ResumeItem) -> Unit = {},
    val onJobRoleChange: (String) -> Unit = {},
    val onModeChange: (InterviewModeOption) -> Unit = {},
    val onMediaChange: (InterviewMedia) -> Unit = {},
    val onLengthChange: (InterviewLength) -> Unit = {},
    val onFollowUpChange: (Boolean) -> Unit = {},
    val onShowInterviewerChange: (Boolean) -> Unit = {},
    val onInterviewerFaceChange: (String) -> Unit = {},
    val onRetryEnvironment: () -> Unit = {},
    val onTestRecording: () -> Unit = {},
    val onStart: () -> Unit = {},
    val onHome: () -> Unit = {},
    val onNavigate: (AppNavDestination) -> Unit = {},
    val onBack: () -> Unit = onHome,
)

/** 면접 시작 전 모드, 이력서, 직무, 시간을 고르고 카메라·마이크를 점검하는 화면. 전화 면접 예약에서도 같은 입력을 쓴다. */
@Composable
fun InterviewSetupScreen(state: InterviewSetupUiState, actions: InterviewSetupActions = InterviewSetupActions()) {
    when (AppTheme.formFactor) {
        AppFormFactor.Tablet -> InterviewSetupTabletScreen(state, actions)
        AppFormFactor.Phone -> InterviewSetupPhoneScreen(state, actions)
    }
}

internal fun ResumeItem.toDropdownOption() =
    AppDropdownOption(id, fileName.removeSuffix(".pdf"), "$fileName · $createdAt", AppIcons.Document)

// 프리뷰·디버그(FigmaStates) 전용 예시 데이터. 운영 경로에서는 쓰지 않는다.
internal val sampleSetupState = InterviewSetupUiState(
    resumes = listOf(
        ResumeItem("1", "김건우_안드로이드_이력서.pdf", "10.24 등록"),
        ResumeItem("2", "백엔드_이력서.pdf", "11.02 등록"),
    ),
    selectedResumeId = "1",
    jobRole = "안드로이드 개발",
    environment = EnvironmentCheck(cameraReady = true, micLevel = 0.6f, micDetected = true, notice = "조용한 곳에서 태블릿을 고정하고 시작해주세요."),
    userName = "건우",
)

internal val cameraErrorSetupState = sampleSetupState.copy(
    environment = EnvironmentCheck(cameraReady = false, cameraError = "카메라를 사용할 수 없어요. 권한을 확인해주세요."),
)
