package moe.misakachan.chapssalddeok.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import moe.misakachan.chapssalddeok.presentation.debug.ComponentGalleryScreen
import moe.misakachan.chapssalddeok.presentation.debug.ConnectionCheckRoute
import moe.misakachan.chapssalddeok.presentation.history.HistoryActions
import moe.misakachan.chapssalddeok.presentation.history.HistoryEntry
import moe.misakachan.chapssalddeok.presentation.history.HistoryScreen
import moe.misakachan.chapssalddeok.presentation.history.HistoryUiState
import moe.misakachan.chapssalddeok.presentation.home.HomeActions
import moe.misakachan.chapssalddeok.presentation.home.HomeRoute
import moe.misakachan.chapssalddeok.presentation.interview.InterviewRoomActions
import moe.misakachan.chapssalddeok.presentation.interview.InterviewRoomScreen
import moe.misakachan.chapssalddeok.presentation.interview.InterviewRoomUiState
import moe.misakachan.chapssalddeok.presentation.interview.InterviewSetupActions
import moe.misakachan.chapssalddeok.presentation.interview.InterviewSetupScreen
import moe.misakachan.chapssalddeok.presentation.interview.InterviewSetupUiState
import moe.misakachan.chapssalddeok.presentation.interview.RoomPhase
import moe.misakachan.chapssalddeok.presentation.login.LoginActions
import moe.misakachan.chapssalddeok.presentation.login.LoginScreen
import moe.misakachan.chapssalddeok.presentation.phone.PhoneScheduleActions
import moe.misakachan.chapssalddeok.presentation.phone.PhoneScheduleItem
import moe.misakachan.chapssalddeok.presentation.phone.PhoneScheduleScreen
import moe.misakachan.chapssalddeok.presentation.phone.PhoneScheduleUiState
import moe.misakachan.chapssalddeok.presentation.report.ReportActions
import moe.misakachan.chapssalddeok.presentation.report.ReportScreen
import moe.misakachan.chapssalddeok.presentation.report.ReportUiState
import moe.misakachan.chapssalddeok.presentation.resume.ResumeActions
import moe.misakachan.chapssalddeok.presentation.resume.ResumeItem
import moe.misakachan.chapssalddeok.presentation.resume.ResumeScreen
import moe.misakachan.chapssalddeok.presentation.resume.ResumeUiState
import moe.misakachan.chapssalddeok.ui.component.layout.AppNavDestination

object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val RESUMES = "resumes"
    const val SETUP = "interview/setup"
    const val ROOM = "interview/room"
    const val REPORT = "report"
    const val HISTORY = "history"
    const val PHONE = "phone"
    const val CONNECTION_CHECK = "debug/connection"
    const val COMPONENT_GALLERY = "debug/components"

    fun of(destination: AppNavDestination): String = when (destination) {
        AppNavDestination.Home -> HOME
        AppNavDestination.Interview -> SETUP
        AppNavDestination.Resume -> RESUMES
        AppNavDestination.History -> HISTORY
        AppNavDestination.Phone -> PHONE
    }
}

/** 내비게이션 틀(사이드바·하단 바)에서 항목을 눌렀을 때의 이동. 같은 항목은 한 번만 쌓는다. */
private fun NavController.navigateTo(destination: AppNavDestination) {
    navigate(Routes.of(destination)) {
        popUpTo(Routes.HOME)
        launchSingleTop = true
    }
}

/**
 * 와이어프레임 단계의 화면 연결. 데이터는 모두 임시 값이고, 연동 단계에서 화면별 ViewModel과 저장소로 바꾼다.
 * 화면은 폰/태블릿 파일이 따로이며 같은 상태·동작 객체를 받는다. 서버 응답 모양은 docs/api.md(백엔드 저장소)를 따른다.
 */
@Composable
fun AppNavHost() {
    val nav = rememberNavController()
    val navigate: (AppNavDestination) -> Unit = { nav.navigateTo(it) }
    val sampleResumes = remember { listOf(ResumeItem("r1", "백엔드_이력서.pdf", "11.10 등록")) }
    var setup by remember { mutableStateOf(InterviewSetupUiState(sampleResumes, "r1", "백엔드 개발자")) }

    NavHost(navController = nav, startDestination = Routes.LOGIN) {
        composable(Routes.LOGIN) {
            LoginScreen(
                LoginActions(
                    onLogin = { nav.navigate(Routes.HOME) { popUpTo(Routes.LOGIN) { inclusive = true } } },
                    onConnectionCheck = { nav.navigate(Routes.CONNECTION_CHECK) },
                    onComponentGallery = { nav.navigate(Routes.COMPONENT_GALLERY) },
                ),
            )
        }
        composable(Routes.CONNECTION_CHECK) { ConnectionCheckRoute(onBack = { nav.popBackStack() }) }
        composable(Routes.COMPONENT_GALLERY) { ComponentGalleryScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.HOME) {
            HomeRoute(
                HomeActions(
                    onStartInterview = { navigate(AppNavDestination.Interview) },
                    onManageResume = { navigate(AppNavDestination.Resume) },
                    onOpenReport = { nav.navigate(Routes.REPORT) },
                    onCheckSchedule = { navigate(AppNavDestination.Phone) },
                    onNavigate = navigate,
                ),
            )
        }
        composable(Routes.RESUMES) {
            ResumeScreen(ResumeUiState(sampleResumes), ResumeActions(onNavigate = navigate))
        }
        composable(Routes.SETUP) {
            InterviewSetupScreen(
                state = setup,
                actions = InterviewSetupActions(
                    onSelectResume = { setup = setup.copy(selectedResumeId = it.id) },
                    onJobRoleChange = { setup = setup.copy(jobRole = it) },
                    onModeChange = { setup = setup.copy(mode = it) },
                    onMediaChange = { setup = setup.copy(media = it) },
                    onLengthChange = { setup = setup.copy(length = it) },
                    onFollowUpChange = { setup = setup.copy(followUp = it) },
                    onStart = { nav.navigate(Routes.ROOM) },
                    onHome = { navigate(AppNavDestination.Home) },
                    onNavigate = navigate,
                ),
            )
        }
        composable(Routes.ROOM) {
            var room by remember {
                mutableStateOf(
                    InterviewRoomUiState(
                        number = 1, total = 5, question = "간단히 자기소개를 해 주세요.",
                        phase = RoomPhase.READY, jobRole = "백엔드 개발자", elapsedText = "00:00",
                    ),
                )
            }
            InterviewRoomScreen(
                state = room,
                actions = InterviewRoomActions(
                    onStartAnswer = { room = room.copy(phase = RoomPhase.LISTENING) },
                    onEndAnswer = { room = room.copy(phase = RoomPhase.FINISHED, transcript = "(답변 전사 예시)") },
                    onFinish = { room = room.copy(phase = RoomPhase.FINISHED) },
                    onViewReport = { nav.navigate(Routes.REPORT) { popUpTo(Routes.HOME) } },
                ),
            )
        }
        composable(Routes.REPORT) {
            ReportScreen(
                ReportUiState(
                    pass = true,
                    overallScore = 77,
                    summary = "논리적으로 답했으나 간투사가 많았습니다.",
                    strengths = listOf("구체적인 사례를 들어 설명함"),
                    improvements = listOf("'음', '어' 줄이기"),
                    speechMetrics = listOf("말 속도" to "312 음절/분", "간투사" to "6회"),
                    ncsScores = listOf("의사소통" to 80, "문제해결" to 75),
                ),
                ReportActions(onNavigate = navigate),
            )
        }
        composable(Routes.HISTORY) {
            HistoryScreen(
                HistoryUiState(
                    listOf(
                        HistoryEntry("s1", "2026-11-10", "백엔드 개발자", 77, true),
                        HistoryEntry("s2", "2026-11-08", "백엔드 개발자", 52, false),
                    ),
                ),
                HistoryActions(onOpen = { nav.navigate(Routes.REPORT) }, onNavigate = navigate),
            )
        }
        composable(Routes.PHONE) {
            PhoneScheduleScreen(
                PhoneScheduleUiState(listOf(PhoneScheduleItem("p1", "11월 14일 오후 8:00", "백엔드 개발자"))),
                PhoneScheduleActions(onNavigate = navigate),
            )
        }
    }
}
