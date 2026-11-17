package moe.misakachan.chapssalddeok.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import moe.misakachan.chapssalddeok.presentation.debug.ComponentGalleryScreen
import moe.misakachan.chapssalddeok.presentation.debug.ConnectionCheckRoute
import moe.misakachan.chapssalddeok.presentation.history.HistoryEntry
import moe.misakachan.chapssalddeok.presentation.history.HistoryScreen
import moe.misakachan.chapssalddeok.presentation.home.HomeActions
import moe.misakachan.chapssalddeok.presentation.home.HomeRoute
import moe.misakachan.chapssalddeok.presentation.interview.InterviewRoomScreen
import moe.misakachan.chapssalddeok.presentation.interview.InterviewRoomUiState
import moe.misakachan.chapssalddeok.presentation.interview.InterviewSetupScreen
import moe.misakachan.chapssalddeok.presentation.interview.InterviewSetupUiState
import moe.misakachan.chapssalddeok.presentation.interview.RoomPhase
import moe.misakachan.chapssalddeok.presentation.login.LoginScreen
import moe.misakachan.chapssalddeok.presentation.phone.PhoneScheduleItem
import moe.misakachan.chapssalddeok.presentation.phone.PhoneScheduleScreen
import moe.misakachan.chapssalddeok.presentation.report.ReportScreen
import moe.misakachan.chapssalddeok.presentation.report.ReportUiState
import moe.misakachan.chapssalddeok.presentation.resume.ResumeItem
import moe.misakachan.chapssalddeok.presentation.resume.ResumeScreen
import moe.misakachan.chapssalddeok.presentation.resume.ResumeUiState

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
}

/**
 * 와이어프레임 단계의 화면 연결. 데이터는 모두 임시 값이고, 연동 단계에서 화면별 ViewModel과 저장소로 바꾼다.
 * 서버 응답 모양은 docs/api.md(백엔드 저장소)를 따른다.
 */
@Composable
fun AppNavHost() {
    val nav = rememberNavController()
    val back: () -> Unit = { nav.popBackStack() }
    val sampleResumes = remember { listOf(ResumeItem("r1", "백엔드_이력서.pdf", "2026-11-10")) }
    var setup by remember { mutableStateOf(InterviewSetupUiState(sampleResumes)) }

    NavHost(navController = nav, startDestination = Routes.LOGIN) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onLogin = { nav.navigate(Routes.HOME) { popUpTo(Routes.LOGIN) { inclusive = true } } },
                onConnectionCheck = { nav.navigate(Routes.CONNECTION_CHECK) },
                onComponentGallery = { nav.navigate(Routes.COMPONENT_GALLERY) },
            )
        }
        composable(Routes.CONNECTION_CHECK) { ConnectionCheckRoute(onBack = back) }
        composable(Routes.COMPONENT_GALLERY) { ComponentGalleryScreen(onBack = back) }
        composable(Routes.HOME) {
            HomeRoute(
                HomeActions(
                    onStartInterview = { nav.navigate(Routes.SETUP) },
                    onResumes = { nav.navigate(Routes.RESUMES) },
                    onHistory = { nav.navigate(Routes.HISTORY) },
                    onPhoneSchedule = { nav.navigate(Routes.PHONE) },
                ),
            )
        }
        composable(Routes.RESUMES) {
            ResumeScreen(ResumeUiState(sampleResumes), onBack = back, onUpload = {}, onDelete = {})
        }
        composable(Routes.SETUP) {
            InterviewSetupScreen(
                state = setup,
                onBack = back,
                onSelectResume = { setup = setup.copy(selectedResumeId = it.id) },
                onJobRoleChange = { setup = setup.copy(jobRole = it) },
                onStart = { nav.navigate(Routes.ROOM) },
            )
        }
        composable(Routes.ROOM) {
            var room by remember {
                mutableStateOf(InterviewRoomUiState(1, 5, "간단히 자기소개를 해 주세요.", phase = RoomPhase.ASKING))
            }
            InterviewRoomScreen(
                state = room,
                onStartAnswer = { room = room.copy(phase = RoomPhase.LISTENING) },
                onEndAnswer = { room = room.copy(phase = RoomPhase.FINISHED, transcript = "(답변 전사 예시)") },
                onFinish = { room = room.copy(phase = RoomPhase.FINISHED) },
                onViewReport = { nav.navigate(Routes.REPORT) { popUpTo(Routes.HOME) } },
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
                onBack = back,
            )
        }
        composable(Routes.HISTORY) {
            HistoryScreen(
                listOf(
                    HistoryEntry("s1", "2026-11-10", "백엔드 개발자", 77, true),
                    HistoryEntry("s2", "2026-11-08", "백엔드 개발자", 52, false),
                ),
                onBack = back,
                onOpen = { nav.navigate(Routes.REPORT) },
            )
        }
        composable(Routes.PHONE) {
            PhoneScheduleScreen(
                listOf(PhoneScheduleItem("p1", "2026-11-14 20:00", "백엔드 개발자")),
                onBack = back, onAdd = {}, onCancel = {},
            )
        }
    }
}
