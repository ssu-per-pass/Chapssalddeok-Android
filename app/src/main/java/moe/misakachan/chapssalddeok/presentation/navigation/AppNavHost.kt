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
import moe.misakachan.chapssalddeok.ui.component.layout.LocalOpenSettings
import moe.misakachan.chapssalddeok.ui.component.layout.LocalOpenProfile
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
import moe.misakachan.chapssalddeok.ui.component.layout.LocalOpenSchedule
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
import moe.misakachan.chapssalddeok.domain.phone.PhoneScheduleSync
import moe.misakachan.chapssalddeok.data.phone.CallReadiness
import moe.misakachan.chapssalddeok.presentation.phone.CallSetupRoute
import moe.misakachan.chapssalddeok.presentation.phone.PhoneScheduleRoute
import androidx.navigation.compose.currentBackStackEntryAsState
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
    const val CALL_SETUP = "phone/setup"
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
 * 화면 연결. 데이터는 화면별 ViewModel과 저장소에서 온다.
 * 화면은 폰/태블릿 파일이 따로이며 같은 상태·동작 객체를 받는다. 서버 응답 모양은 docs/api.md(백엔드 저장소)를 따른다.
 */
@Composable
fun AppNavHost(initialFrame: String? = null, pendingScheduleId: String? = null, onPendingScheduleHandled: () -> Unit = {}) {
    val nav = rememberNavController()
    val navigate: (AppNavDestination) -> Unit = { nav.navigateTo(it) }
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
    // 전화면접이 울리는 데 필요한 설정(알림·잠금 화면 표시)이 꺼져 있고 처음 안내를 안 보여 줬다면 홈 전에 안내한다.
    val readiness: CallReadiness = koinInject()
    val needsCallSetup = remember { !readiness.introShown() && readiness.missingRequired().isNotEmpty() && pendingScheduleId == null }
    val startRoute = remember {
        when {
            auth.user.value == null -> Routes.LOGIN
            needsCallSetup -> Routes.CALL_SETUP
            else -> Routes.HOME
        }
    }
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
    // 로그인하면 서버의 대기 중 예약으로 기기 알람을 맞추고, 로그아웃하면 이 기기의 알람을 모두 지운다.
    val phoneSync: PhoneScheduleSync = koinInject()
    LaunchedEffect(authUser?.uid) {
        if (authUser != null) phoneSync.sync() else phoneSync.clear()
    }
    // 예약 알림을 눌러 들어오면 전화면접 화면으로 가서 면접을 시작한다. 로그인 전이면 로그인 뒤에 간다.
    val currentRoute = nav.currentBackStackEntryAsState().value?.destination?.route
    LaunchedEffect(pendingScheduleId, authUser?.uid, currentRoute) {
        if (pendingScheduleId != null && authUser != null && currentRoute != null && currentRoute != Routes.LOGIN && currentRoute != Routes.PHONE) {
            navigate(AppNavDestination.Phone)
        }
    }
    CompositionLocalProvider(
        LocalOpenSettings provides { nav.openAccountPage(Routes.ACCOUNT_SETTINGS) },
        LocalOpenProfile provides { nav.openAccountPage(AccountSection.Profile.route()) },
        LocalOpenSchedule provides { navigate(AppNavDestination.Phone) },
        LocalProfileStatus provides (profile?.jobStatus?.takeIf { it.isNotBlank() } ?: "취업 준비 중"),
    ) {

    NavHost(navController = nav, startDestination = initialFrame?.let { if (it.startsWith("route:")) it.removePrefix("route:") else "debug/frame/$it" } ?: startRoute) {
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
                onSignedIn = {
                    val next = when {
                        pendingScheduleId != null -> Routes.PHONE
                        !readiness.introShown() && readiness.missingRequired().isNotEmpty() -> Routes.CALL_SETUP
                        else -> Routes.HOME
                    }
                    nav.navigate(next) { popUpTo(Routes.LOGIN) { inclusive = true } }
                },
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
            PhoneScheduleRoute(
                userName = userName,
                pendingScheduleId = pendingScheduleId,
                onPendingHandled = onPendingScheduleHandled,
                onStarted = { nav.navigate(Routes.room(it)) },
                onCallSetup = { nav.navigate(Routes.CALL_SETUP) },
                onNavigate = navigate,
            )
        }
        composable(Routes.CALL_SETUP) {
            CallSetupRoute(onDone = {
                // 처음 안내에서 왔으면 홈으로, 예약 화면에서 왔으면 돌아간다.
                if (nav.previousBackStackEntry != null) nav.popBackStack()
                else nav.navigate(Routes.HOME) { popUpTo(nav.graph.id) { inclusive = true } }
            })
        }
    }
    }
}
