package moe.misakachan.chapssalddeok.presentation.debug

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import moe.misakachan.chapssalddeok.presentation.home.*
import moe.misakachan.chapssalddeok.presentation.history.*
import moe.misakachan.chapssalddeok.presentation.interview.*
import moe.misakachan.chapssalddeok.presentation.login.*
import moe.misakachan.chapssalddeok.presentation.report.*
import moe.misakachan.chapssalddeok.presentation.resume.*
import moe.misakachan.chapssalddeok.ui.component.*
import moe.misakachan.chapssalddeok.ui.component.layout.*
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

data class DesignFrame(val id: String, val name: String)
val designFrames = listOf(
    DesignFrame("197:5076", "A-S01 · 면접 설정 — AI면접관 얼굴 설정 · 연습 모드"),
    DesignFrame("197:5266", "A-S01 · 면접 설정 — 카메라 오류 · 연습 모드"),
    DesignFrame("197:5453", "A-S01 · 면접 설정 — 기본 · 연습 모드"),
    DesignFrame("197:5639", "I01 · 연습 모드 — 질문 듣기"),
    DesignFrame("197:5689", "I01 · 연습 모드 — 질문 듣기 / 몰입형 화상 면접"),
    DesignFrame("197:5716", "I01 · 연습 모드 — 눌러서 답변하기 / 몰입형 화상 면접"),
    DesignFrame("197:5743", "I02 · 연습 모드 — 답변 준비"),
    DesignFrame("197:5783", "I03 · 연습 모드 — 답변 녹음"),
    DesignFrame("197:5835", "I04 · 연습 모드 — 다음 질문 준비"),
    DesignFrame("197:5885", "홈"),
    DesignFrame("197:6055", "B01 · 온보딩 / 로그인 전"),
    DesignFrame("197:6116", "B02 · 로그인 / 홈 진입"),
    DesignFrame("197:6174", "B03 · 회원가입 / 가입 후 로그인"),
    DesignFrame("197:6240", "A-R01 · 이력서 — 초기 업로드"),
    DesignFrame("197:6348", "A-R01 · 이력서 — 초기 업로드"),
    DesignFrame("197:6507", "A-S02 · 면접 설정 — 음성 면접 선택 · 연습 모드"),
    DesignFrame("197:6694", "A-S03 · 음성 면접 — 마이크 입력 미감지 · 연습 모드"),
    DesignFrame("197:6882", "A-R01 · 이력서 — 업로드 완료"),
    DesignFrame("197:6964", "A-R01 · 이력서 — 업로드"),
    DesignFrame("197:7047", "A-R02 · 이력서 — 초기 추출 확인"),
    DesignFrame("197:7175", "I02 · 연습 모드 — 답변 녹음 중 / 다시 눌러 정지"),
    DesignFrame("202:4629", "I01 · 실전 모드 — 질문 듣기 / 몰입형 화상 면접"),
    DesignFrame("202:4683", "I02 · 실전 모드 — 답변 녹음 중 / 다시 눌러 정지"),
    DesignFrame("202:3656", "A-F01 · 결과 리포트 — 초기 종합 요약"),
    DesignFrame("202:3810", "A-F02 · 결과 리포트 — 초기 질문 상세"),
    DesignFrame("218:5108", "A-F00 · 결과 리포트 — 요약 생성 중"),
    DesignFrame("218:5359", "A-F00 · 결과 리포트 — 요약 생성 중"),
    DesignFrame("218:5612", "L05 · 면접 기록 — 기록 없음"),
    DesignFrame("218:5673", "면접 기록 — 이전 면접 리스트"),
    DesignFrame("218:5776", "면접 기록 — 필터 펼침"),
)

@Composable
fun FigmaStatesScreen(onOpen: (String) -> Unit, onBack: () -> Unit) {
    AppScaffold("Figma 화면 상태", onBack = onBack) {
        Text("카메라 오류와 로딩 상태는 이곳에서 고정해 재현할 수 있어요. 시스템 뒤로가기로 목록에 돌아옵니다.",
            style = AppTheme.typography.body, color = AppTheme.colors.textSecondary)
        designFrames.forEach { frame ->
            AppCard(onClick = { onOpen(frame.id) }) {
                Text(frame.name, style = AppTheme.typography.bodyStrong, color = AppTheme.colors.textPrimary)
                Text(frame.id, style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
            }
        }
    }
}

/** Uses real screen implementations, not static screenshots or duplicate screen mockups. */
@Composable
fun FigmaFrameScreen(
    id: String, onNavigate: (AppNavDestination) -> Unit, onExit: () -> Unit,
    onStart: (InterviewSetupUiState) -> Unit, onReport: () -> Unit,
) {
    BackHandler { onExit() }
    val resumeIds = listOf("197:6240", "197:6348", "197:6882", "197:6964", "197:7047")
    val setupIds = listOf("197:5076", "197:5266", "197:5453", "197:6507", "197:6694")
    val reportIds = listOf("202:3656", "202:3810", "218:5108", "218:5359")
    val historyIds = listOf("218:5612", "218:5673", "218:5776")
    when {
        id in listOf("197:6055", "197:6116", "197:6174") -> AuthFlowScreen(
            LoginActions(onLogin = { onNavigate(AppNavDestination.Home) }, onComponentGallery = onExit),
            when(id) { "197:6116" -> AuthStage.Login; "197:6174" -> AuthStage.Signup; else -> AuthStage.Welcome })
        id == "197:5885" -> HomeScreen(sampleHomeState, HomeActions(
            onStartInterview = { onNavigate(AppNavDestination.Interview) },
            onManageResume = { onNavigate(AppNavDestination.Resume) }, onNavigate = onNavigate,
            onOpenReport = onReport, onCheckSchedule = { onNavigate(AppNavDestination.Phone) }))
        id in resumeIds -> ResumeRegistrationScreen(
            sampleRegistrationState(when(id) { "197:6240" -> 1; "197:6882" -> 3; "197:7047" -> 2; else -> 0 }),
            ResumeRegistrationActions(onExit = onExit, onFinish = { onNavigate(AppNavDestination.Interview) }, onNavigate = onNavigate),
            showSteps = id !in listOf("197:6964", "197:6882"))
        id in setupIds -> {
            var state by remember(id) { mutableStateOf(sampleSetupState.copy(
                showInterviewer = id != "197:5453",
                media = if(id in listOf("197:6507", "197:6694")) InterviewMedia.VOICE else InterviewMedia.VIDEO,
                environment = when(id) {
                    "197:5266" -> sampleSetupState.environment.copy(cameraReady = false, cameraError = "카메라 연결 확인 필요")
                    "197:6694" -> sampleSetupState.environment.copy(micDetected = false, micLevel = 0f)
                    else -> sampleSetupState.environment
                })) }
            InterviewSetupScreen(state, InterviewSetupActions(
                onSelectResume = { state = state.copy(selectedResumeId = it.id) },
                onJobRoleChange = { state = state.copy(jobRole = it) },
                onModeChange = { state = state.copy(mode = it) }, onMediaChange = { state = state.copy(media = it) },
                onLengthChange = { state = state.copy(length = it) }, onFollowUpChange = { state = state.copy(followUp = it) },
                onShowInterviewerChange = { state = state.copy(showInterviewer = it) },
                onInterviewerFaceChange = { state = state.copy(interviewerFace = it) },
                onRetryEnvironment = { state = state.copy(environment = sampleSetupState.environment) },
                onTestRecording = { state = state.copy(environment = state.environment.copy(notice = "샘플 녹음 테스트 완료")) },
                onStart = { onStart(state) }, onHome = { onNavigate(AppNavDestination.Home) }, onNavigate = onNavigate))
        }
        id in reportIds -> ReportScreen(sampleReportState.copy(
            phase = when(id) { "202:3810" -> ReportPhase.Detail; "218:5108", "218:5359" -> ReportPhase.Loading; else -> ReportPhase.Summary },
            loadingSkeleton = id == "218:5108"), ReportActions(onNavigate, { onStart(sampleSetupState) }))
        id in historyIds -> {
            val entries = if(id == "218:5612") emptyList() else listOf(
                HistoryEntry("s1", "2026-10-25", "안드로이드 개발", 77, true),
                HistoryEntry("s2", "2026-10-24", "안드로이드 개발", 77, true, time = "오후 8:10", duration = "10분 44초"),
                HistoryEntry("s3", "2026-10-22", "안드로이드 개발", 77, true, time = "오후 6:30", duration = "11분 02초"),
                HistoryEntry("s4", "2026-10-20", "안드로이드 개발", 77, true, time = "오후 7:00", duration = "9분 18초"),
                HistoryEntry("s5", "2026-10-18", "안드로이드 개발", 77, true, time = "오후 9:10", duration = "8분 42초"))
            HistoryScreen(HistoryUiState(entries, "건우", id == "218:5776"), HistoryActions({ onReport() }, onNavigate))
        }
        else -> {
            val immersive = id in listOf("197:5689", "197:5716", "197:7175", "202:4629", "202:4683")
            val real = id.startsWith("202:")
            var room by remember(id) { mutableStateOf(sampleRoomAsking.copy(
                immersive = immersive, modeLabel = if(real) "실전 모드" else "연습 모드",
                pausable = !real, elapsedText = if(real) null else "05:00",
                phase = when(id) {
                    "197:5743", "197:5716" -> RoomPhase.READY
                    "197:5783", "197:7175", "202:4683" -> RoomPhase.LISTENING
                    "197:5835" -> RoomPhase.PROCESSING
                    else -> RoomPhase.ASKING
                }, answerElapsedText = if(immersive) "00:08" else "01:24")) }
            InterviewRoomScreen(room, InterviewRoomActions(
                onStartAnswer = { room = room.copy(phase = RoomPhase.LISTENING) },
                onEndAnswer = { room = room.copy(phase = RoomPhase.PROCESSING) },
                onReplay = { room = room.copy(phase = RoomPhase.ASKING) },
                onPause = { room = room.copy(phase = RoomPhase.READY) },
                onFinish = { room = room.copy(phase = RoomPhase.FINISHED) }, onViewReport = onReport))
        }
    }
}
