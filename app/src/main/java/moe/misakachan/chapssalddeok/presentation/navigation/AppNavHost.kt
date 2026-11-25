package moe.misakachan.chapssalddeok.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.activity.compose.BackHandler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import moe.misakachan.chapssalddeok.ui.component.AppButton
import moe.misakachan.chapssalddeok.presentation.debug.FigmaStatesScreen
import moe.misakachan.chapssalddeok.presentation.debug.FigmaFrameScreen
import moe.misakachan.chapssalddeok.presentation.resume.ResumeRegistrationRoute
import moe.misakachan.chapssalddeok.presentation.report.ReportPhase
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import androidx.lifecycle.viewmodel.compose.viewModel
import moe.misakachan.chapssalddeok.ui.component.layout.LocalSampleSettings
import moe.misakachan.chapssalddeok.ui.component.layout.LocalSampleProfile
import moe.misakachan.chapssalddeok.ui.component.layout.LocalProfileStatus
import moe.misakachan.chapssalddeok.presentation.account.AccountRoute
import moe.misakachan.chapssalddeok.presentation.account.AccountSection
import moe.misakachan.chapssalddeok.presentation.account.SettingsRoute
import moe.misakachan.chapssalddeok.domain.settings.SettingsRepository
import moe.misakachan.chapssalddeok.domain.user.UserRepository
import moe.misakachan.chapssalddeok.domain.user.shownName
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import moe.misakachan.chapssalddeok.presentation.home.HomeRoute
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import android.widget.Toast
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import moe.misakachan.chapssalddeok.domain.error.AppError
import moe.misakachan.chapssalddeok.presentation.interview.InterviewRoomRoute
import moe.misakachan.chapssalddeok.presentation.interview.InterviewSetupRoute
import moe.misakachan.chapssalddeok.presentation.interview.InterviewStarter
import moe.misakachan.chapssalddeok.presentation.debug.ComponentGalleryScreen
import moe.misakachan.chapssalddeok.presentation.debug.ConnectionCheckRoute
import moe.misakachan.chapssalddeok.presentation.history.HistoryActions
import moe.misakachan.chapssalddeok.presentation.history.HistoryRoute
import moe.misakachan.chapssalddeok.presentation.home.HomeActions
import moe.misakachan.chapssalddeok.ui.component.layout.LocalSampleSchedule
import moe.misakachan.chapssalddeok.presentation.interview.InterviewRoomActions
import moe.misakachan.chapssalddeok.presentation.interview.InterviewRoomScreen
import moe.misakachan.chapssalddeok.presentation.interview.InterviewRoomUiState
import moe.misakachan.chapssalddeok.presentation.interview.InterviewSetupActions
import moe.misakachan.chapssalddeok.presentation.interview.InterviewSetupScreen
import moe.misakachan.chapssalddeok.presentation.interview.InterviewSetupUiState
import moe.misakachan.chapssalddeok.presentation.interview.RoomPhase
import moe.misakachan.chapssalddeok.presentation.login.LoginActions
import moe.misakachan.chapssalddeok.presentation.login.LoginRoute
import moe.misakachan.chapssalddeok.domain.auth.AuthRepository
import org.koin.compose.koinInject
import moe.misakachan.chapssalddeok.presentation.phone.PhoneScheduleActions
import moe.misakachan.chapssalddeok.presentation.phone.PhoneScheduleItem
import moe.misakachan.chapssalddeok.presentation.phone.PhoneScheduleScreen
import moe.misakachan.chapssalddeok.presentation.phone.PhoneScheduleUiState
import moe.misakachan.chapssalddeok.presentation.report.ReportActions
import moe.misakachan.chapssalddeok.presentation.report.ReportRoute
import moe.misakachan.chapssalddeok.presentation.report.ReportUiState
import moe.misakachan.chapssalddeok.presentation.resume.ResumeRoute
import moe.misakachan.chapssalddeok.presentation.resume.ResumeViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import org.koin.androidx.compose.koinViewModel
import moe.misakachan.chapssalddeok.ui.component.layout.AppNavDestination

object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val RESUMES = "resumes"
    const val SETUP = "interview/setup"
    const val ROOM = "interview/room/{sessionId}"
    fun room(sessionId: String) = "interview/room/$sessionId"
    const val REPORT = "report/{interviewId}"
    fun report(interviewId: String) = "report/$interviewId"
    const val HISTORY = "history"
    const val PHONE = "phone"
    const val ACCOUNT_SETTINGS = "account/settings"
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

private fun AccountSection.route() = "account/${name.lowercase()}"

private fun NavController.openAccountPage(route: String) {
    if (currentDestination?.route != route && !popBackStack(route, inclusive = false)) {
        navigate(route) { launchSingleTop = true }
    }
}

/**
 * 와이어프레임 단계의 화면 연결. 데이터는 모두 임시 값이고, 연동 단계에서 화면별 ViewModel과 저장소로 바꾼다.
 * 화면은 폰/태블릿 파일이 따로이며 같은 상태·동작 객체를 받는다. 서버 응답 모양은 docs/api.md(백엔드 저장소)를 따른다.
 */
@Composable
fun AppNavHost(initialFrame: String? = null) {
    val nav = rememberNavController()
    val navigate: (AppNavDestination) -> Unit = { nav.navigateTo(it) }
    val session: SampleSession = viewModel()
    val auth: AuthRepository = koinInject()
    val users: UserRepository = koinInject()
    val settings: SettingsRepository = koinInject()
    val profile by users.profile.collectAsStateWithLifecycle()
    val authUser by auth.user.collectAsStateWithLifecycle()
    val feedbackVisible by settings.feedbackVisible.collectAsStateWithLifecycle()
    // 서버 프로필이 오기 전에는 Firebase 계정의 이름·이메일로 대신한다.
    val userName = profile?.shownName()?.takeIf { it.isNotBlank() }
        ?: (authUser?.displayName?.takeIf { it.isNotBlank() } ?: authUser?.email?.substringBefore('@')).orEmpty()
    // 시작 화면은 로그인 상태로 한 번만 정한다. 이후 로그아웃은 아래 LaunchedEffect가 LOGIN으로 보낸다.
    val startRoute = remember { if (auth.user.value != null) Routes.HOME else Routes.LOGIN }
    LaunchedEffect(auth) {
        var wasSignedIn = auth.user.value != null
        auth.user.collect { user ->
            if (wasSignedIn && user == null) {
                nav.navigate(Routes.LOGIN) { popUpTo(nav.graph.id) { inclusive = true } }
            }
            wasSignedIn = user != null
        }
    }
    val starter: InterviewStarter = koinInject()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // 리포트의 "이 질문 다시 연습하기": 질문 하나로 새 면접을 만들어 면접방으로 간다.
    val retryQuestion: (String) -> Unit = { text ->
        scope.launch {
            starter.retryQuestion(text).fold(
                onSuccess = { nav.navigate(Routes.room(it)) },
                onFailure = { Toast.makeText(context, (it as? AppError)?.message ?: AppError.UNKNOWN_MESSAGE, Toast.LENGTH_SHORT).show() },
            )
        }
    }
    var booking by rememberSaveable { mutableStateOf(false) }
    var cancel by remember { mutableStateOf<PhoneScheduleItem?>(null) }
    SampleDialogs(session, profile?.jobRole.orEmpty(), booking, { booking = false }, cancel, { cancel = null })
    CompositionLocalProvider(
        LocalSampleSettings provides { nav.openAccountPage(Routes.ACCOUNT_SETTINGS) },
        LocalSampleProfile provides { nav.openAccountPage(AccountSection.Profile.route()) },
        LocalSampleSchedule provides { navigate(AppNavDestination.Phone) },
        LocalProfileStatus provides (profile?.jobStatus?.takeIf { it.isNotBlank() } ?: "취업 준비 중"),
    ) {

    NavHost(navController = nav, startDestination = initialFrame?.let { "debug/frame/$it" } ?: startRoute) {
        composable("debug/figma") { FigmaStatesScreen({ nav.navigate("debug/frame/$it") }, { nav.popBackStack() }) }
        composable("debug/frame/{nodeId}") { entry ->
            FigmaFrameScreen(entry.arguments?.getString("nodeId").orEmpty(), navigate,
                onExit = { if (!nav.popBackStack()) nav.navigate(Routes.HOME) },
                onStart = { nav.navigate(Routes.SETUP) },
                onReport = { nav.navigate(Routes.HISTORY) })
        }
        composable("resumes/register") {
            ResumeRegistrationRoute(
                onNavigate = navigate,
                onBack = { nav.popBackStack() },
                // 새 이력서는 목록의 맨 위라서, 설정 화면이 열리면 자동으로 고른다.
                onFinish = { _, _ -> navigate(AppNavDestination.Interview) },
            )
        }
        // 면접이 끝나면 이 경로로 온다. 리포트가 만들어지는 동안 같은 화면이 로딩을 보여 주므로 REPORT와 같은 화면이다.
        composable("report/loading/{interviewId}") { entry ->
            ReportRoute(entry.arguments?.getString("interviewId").orEmpty(), userName, ReportActions(onNavigate = navigate, onRetryQuestion = { retryQuestion(it.prompt) }))
        }
        composable(Routes.LOGIN) {
            LoginRoute(
                LoginActions(
                    onConnectionCheck = { nav.navigate(Routes.CONNECTION_CHECK) },
                    onComponentGallery = { nav.navigate(Routes.COMPONENT_GALLERY) },
                ),
                onSignedIn = { nav.navigate(Routes.HOME) { popUpTo(Routes.LOGIN) { inclusive = true } } },
            )
        }
        composable(Routes.CONNECTION_CHECK) { ConnectionCheckRoute(onBack = { nav.popBackStack() }) }
        composable(Routes.COMPONENT_GALLERY) { ComponentGalleryScreen(onBack = { nav.popBackStack() }, onDesignStates = { nav.navigate("debug/figma") }) }
        composable(Routes.HOME) {
            HomeRoute(
                HomeActions(
                    onStartInterview = { navigate(AppNavDestination.Interview) },
                    onManageResume = { navigate(AppNavDestination.Resume) },
                    onCheckSchedule = { navigate(AppNavDestination.Phone) },
                    onNavigate = navigate,
                ),
                onOpenReport = { nav.navigate(Routes.report(it)) },
            )
        }
        AccountSection.entries.forEach { section ->
            composable(section.route()) {
                AccountRoute(
                    section = section,
                    onNavigate = navigate,
                    onBack = { nav.popBackStack() },
                    onSection = { nav.openAccountPage(it.route()) },
                )
            }
        }
        composable(Routes.ACCOUNT_SETTINGS) {
            SettingsRoute(name = userName, onNavigate = navigate, onBack = { nav.popBackStack() })
        }
        composable(Routes.RESUMES) {
            ResumeRoute(onRegister = { nav.navigate("resumes/register") }, onNavigate = navigate)
        }
        composable(Routes.SETUP) {
            InterviewSetupRoute(
                userName = userName,
                onStarted = { nav.navigate(Routes.room(it)) },
                onHome = { navigate(AppNavDestination.Home) },
                onBack = { if (!nav.popBackStack()) navigate(AppNavDestination.Home) },
                onNavigate = navigate,
            )
        }
        composable(Routes.ROOM, arguments = listOf(navArgument("sessionId") { type = NavType.StringType })) { entry ->
            InterviewRoomRoute(
                sessionId = entry.arguments?.getString("sessionId").orEmpty(),
                onViewReport = { id -> nav.navigate("report/loading/$id") { popUpTo(Routes.ROOM) { inclusive = true } } },
                onExit = { navigate(AppNavDestination.Home) },
            )
        }
        composable(Routes.REPORT) { entry ->
            ReportRoute(entry.arguments?.getString("interviewId").orEmpty(), userName, ReportActions(onNavigate = navigate, onRetryQuestion = { retryQuestion(it.prompt) }))
        }
        composable(Routes.HISTORY) {
            HistoryRoute(userName, HistoryActions(onNavigate = navigate), onOpenReport = { nav.navigate(Routes.report(it)) })
        }
        composable(Routes.PHONE) {
            PhoneScheduleScreen(
                PhoneScheduleUiState(session.schedules, userName),
                PhoneScheduleActions(onAdd = { booking = true }, onCancel = { cancel = it }, onNavigate = navigate),
            )
        }
    }
    }
}
