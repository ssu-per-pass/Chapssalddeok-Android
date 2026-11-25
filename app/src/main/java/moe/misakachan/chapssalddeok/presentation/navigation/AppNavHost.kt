package moe.misakachan.chapssalddeok.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.activity.compose.BackHandler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import moe.misakachan.chapssalddeok.ui.component.AppButton
import moe.misakachan.chapssalddeok.presentation.debug.FigmaStatesScreen
import moe.misakachan.chapssalddeok.presentation.debug.FigmaFrameScreen
import moe.misakachan.chapssalddeok.presentation.resume.ResumeRegistrationScreen
import moe.misakachan.chapssalddeok.presentation.report.ReportPhase
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import androidx.lifecycle.viewmodel.compose.viewModel
import moe.misakachan.chapssalddeok.ui.component.layout.LocalSampleSettings
import moe.misakachan.chapssalddeok.ui.component.layout.LocalSampleProfile
import moe.misakachan.chapssalddeok.ui.component.layout.LocalProfileStatus
import moe.misakachan.chapssalddeok.presentation.account.AccountScreen
import moe.misakachan.chapssalddeok.presentation.account.AccountSection
import moe.misakachan.chapssalddeok.presentation.account.AccountSettingsScreen
import moe.misakachan.chapssalddeok.presentation.home.HomeScreen
import moe.misakachan.chapssalddeok.presentation.home.sampleHomeState
import moe.misakachan.chapssalddeok.presentation.home.HomeResume
import moe.misakachan.chapssalddeok.presentation.home.HomeCall
import moe.misakachan.chapssalddeok.presentation.report.sampleReportState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
    // 시작 화면은 로그인 상태로 한 번만 정한다. 이후 로그아웃은 아래 LaunchedEffect가 LOGIN으로 보낸다.
    val startRoute = remember { if (auth.user.value != null) Routes.HOME else Routes.LOGIN }
    LaunchedEffect(auth) {
        var wasSignedIn = auth.user.value != null
        auth.user.collect { user ->
            // TODO(stage 4): SampleSession을 화면별 ViewModel로 바꾸면 이 임시 연결을 지운다.
            if (user != null) {
                (user.displayName?.takeIf { it.isNotBlank() } ?: user.email?.substringBefore('@'))?.let { session.userName = it }
                user.email?.let { session.profileEmail = it }
            }
            if (wasSignedIn && user == null) {
                nav.navigate(Routes.LOGIN) { popUpTo(nav.graph.id) { inclusive = true } }
            }
            wasSignedIn = user != null
        }
    }
    var setup by session::setup
    val sampleResumes = session.resumes
    var upload by rememberSaveable { mutableStateOf(false) }
    var booking by rememberSaveable { mutableStateOf(false) }
    var cancel by remember { mutableStateOf<PhoneScheduleItem?>(null) }
    var delete by remember { mutableStateOf<ResumeItem?>(null) }
    SampleDialogs(session, upload, { upload = false }, booking, { booking = false }, cancel, { cancel = null }, delete, { delete = null },
        onContinue = { nav.navigate(Routes.SETUP) })
    CompositionLocalProvider(
        LocalSampleSettings provides { nav.openAccountPage(Routes.ACCOUNT_SETTINGS) },
        LocalSampleProfile provides { nav.openAccountPage(AccountSection.Profile.route()) },
        LocalSampleSchedule provides { navigate(AppNavDestination.Phone) },
        LocalProfileStatus provides session.jobProfile.status,
    ) {

    NavHost(navController = nav, startDestination = initialFrame?.let { "debug/frame/$it" } ?: startRoute) {
        composable("debug/figma") { FigmaStatesScreen({ nav.navigate("debug/frame/$it") }, { nav.popBackStack() }) }
        composable("debug/frame/{nodeId}") { entry ->
            FigmaFrameScreen(entry.arguments?.getString("nodeId").orEmpty(), navigate,
                onExit = { if (!nav.popBackStack()) nav.navigate(Routes.HOME) },
                onStart = { state ->
                    session.setup = state.copy(resumes = session.resumes,
                        selectedResumeId = session.resumes.firstOrNull { it.id == state.selectedResumeId }?.id ?: session.resumes.firstOrNull()?.id)
                    session.start()
                    nav.navigate(Routes.ROOM)
                },
                onReport = { nav.navigate(Routes.report(session.latestResult.id)) })
        }
        composable("resumes/register") {
            ResumeRegistrationScreen(navigate, { nav.popBackStack() }, { name, role, summary ->
                if (session.resumes.size < 5) {
                    val item = ResumeItem(java.util.UUID.randomUUID().toString(), "$name.pdf", java.time.LocalDate.now().toString(), jobRole = role, extractedText = summary)
                    session.resumes = listOf(item) + session.resumes
                    setup = setup.copy(selectedResumeId = item.id, jobRole = role)
                }
            }, { navigate(AppNavDestination.Interview) }, userName = session.userName)
        }
        composable("report/loading/{interviewId}") { entry ->
            val id = entry.arguments?.getString("interviewId").orEmpty()
            val result = session.result(id)
            if (result == null) {
                moe.misakachan.chapssalddeok.ui.component.AppScaffold("리포트를 열 수 없어요", onBack = { nav.popBackStack() }) {
                    Text("현재 샘플 세션에 이 면접 결과가 없어요.")
                    AppButton("면접 기록으로", { navigate(AppNavDestination.History) })
                }
            } else {
                ReportScreen(result.report.copy(phase = ReportPhase.Loading, loadingSkeleton = true), ReportActions(onNavigate = navigate))
                LaunchedEffect(id) {
                    delay(1800)
                    nav.navigate(Routes.report(id)) { popUpTo("report/loading/{interviewId}") { inclusive = true } }
                }
            }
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
            HomeScreen(
                sampleHomeState.copy(userName = session.userName,
                    practice = sampleHomeState.practice?.copy(subtitle = session.latestResult.report.meta),
                    resume = sampleResumes.firstOrNull()?.let { HomeResume(it.fileName, it.createdAt) },
                    nextCall = session.schedules.firstOrNull()?.let { HomeCall("예약", "", it.scheduledAt, it.jobRole) }),
                HomeActions(
                    onStartInterview = { navigate(AppNavDestination.Interview) },
                    onManageResume = { navigate(AppNavDestination.Resume) },
                    onOpenReport = { nav.navigate(Routes.report(session.latestResult.id)) },
                    onCheckSchedule = { navigate(AppNavDestination.Phone) },
                    onNavigate = navigate,
                ),
            )
        }
        AccountSection.entries.forEach { section ->
            composable(section.route()) {
                AccountScreen(
                    section = section,
                    name = session.userName,
                    email = session.profileEmail,
                    job = session.jobProfile,
                    onNavigate = navigate,
                    onBack = { nav.popBackStack() },
                    onSection = { nav.openAccountPage(it.route()) },
                    onSaveBasic = { name, email ->
                        session.userName = name
                        session.profileEmail = email
                        nav.popBackStack()
                    },
                    onSaveJob = { job ->
                        session.jobProfile = job
                        setup = setup.copy(jobRole = job.role)
                        nav.popBackStack()
                    },
                    onLogout = { auth.signOut() }, // user가 null이 되면 위 LaunchedEffect가 LOGIN으로 이동한다.
                )
            }
        }
        composable(Routes.ACCOUNT_SETTINGS) {
            AccountSettingsScreen(
                name = session.userName,
                scheduleAlerts = session.notifications,
                reportAlerts = session.reportNotifications,
                onScheduleAlerts = { session.notifications = it },
                onReportAlerts = { session.reportNotifications = it },
                onNavigate = navigate,
                onBack = { nav.popBackStack() },
            )
        }
        composable(Routes.RESUMES) {
            ResumeScreen(ResumeUiState(sampleResumes, session.userName), ResumeActions(
                onUpload = { if (sampleResumes.size < 5) nav.navigate("resumes/register") },
                onDelete = { delete = it }, onNavigate = navigate))
        }
        composable(Routes.SETUP) {
            InterviewSetupScreen(
                state = setup.copy(resumes = sampleResumes, userName = session.userName),
                actions = InterviewSetupActions(
                    onSelectResume = { setup = setup.copy(selectedResumeId = it.id, jobRole = it.jobRole.ifBlank { setup.jobRole }) },
                    onJobRoleChange = { setup = setup.copy(jobRole = it) },
                    onModeChange = { setup = setup.copy(mode = it) },
                    onMediaChange = { setup = setup.copy(media = it) },
                    onLengthChange = { setup = setup.copy(length = it) },
                    onFollowUpChange = { setup = setup.copy(followUp = it) },
                    onShowInterviewerChange = { setup = setup.copy(showInterviewer = it) },
                    onInterviewerFaceChange = { setup = setup.copy(interviewerFace = it) },
                    onRetryEnvironment = { setup = setup.copy(environment = moe.misakachan.chapssalddeok.presentation.interview.EnvironmentCheck(cameraReady = true, micDetected = true, micLevel = .6f)) },
                    onTestRecording = { setup = setup.copy(environment = setup.environment.copy(notice = "샘플 녹음 테스트 완료 · 입력 정상")) },
                    onStart = { session.start(); nav.navigate(Routes.ROOM) },
                    onHome = { navigate(AppNavDestination.Home) },
                    onBack = { if (!nav.popBackStack()) navigate(AppNavDestination.Home) },
                    onNavigate = navigate,
                ),
            )
        }
        composable(Routes.ROOM) {
            var room by session::room
            var confirmExit by rememberSaveable { mutableStateOf(false) }
            BackHandler(room.phase != RoomPhase.FINISHED) { confirmExit = true }
            if (confirmExit) AlertDialog(onDismissRequest = { confirmExit = false },
                title = { Text("면접을 종료할까요?") }, text = { Text("지금까지의 샘플 답변으로 리포트를 만들어요.") },
                dismissButton = { androidx.compose.material3.TextButton(onClick = { confirmExit = false; session.finish(endedEarly = true) }) {
                    Text("면접 종료", color = moe.misakachan.chapssalddeok.ui.theme.AppTheme.colors.error)
                } },
                confirmButton = { AppButton("계속하기", { confirmExit = false }, fullWidth = false) })
            LaunchedEffect(room.phase, room.number) {
                when (room.phase) {
                    RoomPhase.ASKING -> { delay(1800); room = room.copy(phase = RoomPhase.READY) }
                    RoomPhase.PROCESSING -> { delay(1000); session.answer() }
                    else -> Unit
                }
            }
            LaunchedEffect(Unit) { while (true) { delay(1000); session.tick() } }
            InterviewRoomScreen(
                state = room,
                actions = InterviewRoomActions(
                    onStartAnswer = { session.beginAnswer() },
                    onEndAnswer = { room = room.copy(phase = RoomPhase.PROCESSING, transcript = "샘플 답변을 정리하고 있어요.") },
                    onPause = { room = room.copy(phase = RoomPhase.READY, transcript = "일시정지했어요. 답변하기를 누르면 다시 시작해요.") },
                    onReplay = { room = room.copy(phase = RoomPhase.ASKING) },
                    onFinish = { confirmExit = true },
                    onViewReport = {
                        session.finishedInterviewId?.let { id ->
                            nav.navigate("report/loading/$id") { popUpTo(Routes.ROOM) { inclusive = true } }
                        }
                    },
                ),
            )
        }
        composable(Routes.REPORT) { entry ->
            val result = entry.arguments?.getString("interviewId")?.let(session::result)
            if (result != null) {
                ReportScreen(result.report.copy(userName = session.userName, feedbackVisible = session.feedback), ReportActions(
                    onNavigate = navigate,
                    onRetryQuestion = { question -> session.start(question.prompt); nav.navigate(Routes.ROOM) }))
            } else {
                androidx.compose.foundation.layout.Column {
                    androidx.compose.material3.Text("이 샘플 리포트를 찾을 수 없어요.")
                    moe.misakachan.chapssalddeok.ui.component.AppButton("홈으로", { navigate(AppNavDestination.Home) })
                }
            }
        }
        composable(Routes.HISTORY) {
            HistoryScreen(
                HistoryUiState(session.results.map { it.toHistoryEntry() }, session.userName),
                HistoryActions(onOpen = { entry ->
                    nav.navigate(Routes.report(entry.sessionId))
                }, onNavigate = navigate),
            )
        }
        composable(Routes.PHONE) {
            PhoneScheduleScreen(
                PhoneScheduleUiState(session.schedules, session.userName),
                PhoneScheduleActions(onAdd = { booking = true }, onCancel = { cancel = it }, onNavigate = navigate),
            )
        }
    }
    }
}
