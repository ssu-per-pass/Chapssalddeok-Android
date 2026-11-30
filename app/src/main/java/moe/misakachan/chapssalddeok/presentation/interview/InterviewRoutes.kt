package moe.misakachan.chapssalddeok.presentation.interview

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import moe.misakachan.chapssalddeok.presentation.resume.ResumeViewModel
import moe.misakachan.chapssalddeok.ui.component.AppButton
import moe.misakachan.chapssalddeok.ui.component.AppButtonVariant
import moe.misakachan.chapssalddeok.ui.component.AppScaffold
import moe.misakachan.chapssalddeok.ui.component.layout.AppNavDestination
import moe.misakachan.chapssalddeok.ui.theme.AppTheme
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

private fun Context.granted(permission: String) =
    ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED

/**
 * 면접 설정 화면. 이력서 목록은 [ResumeViewModel]에서, 나머지는 [InterviewSetupViewModel]에서 온다.
 * 마이크(영상 면접이면 카메라도) 권한은 여기서 요청하고, 결과로 환경 점검을 다시 한다.
 */
@Composable
fun InterviewSetupRoute(
    userName: String,
    onStarted: (sessionId: String) -> Unit,
    onHome: () -> Unit,
    onBack: () -> Unit,
    onNavigate: (AppNavDestination) -> Unit,
) {
    val model: InterviewSetupViewModel = koinViewModel()
    val resumeModel: ResumeViewModel = koinViewModel()
    val state by model.uiState.collectAsStateWithLifecycle()
    val resumes by resumeModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { resumeModel.refresh() }
    LaunchedEffect(resumes.resumes) { model.onResumesLoaded(resumes.resumes) }
    LaunchedEffect(state.startedSessionId) {
        state.startedSessionId?.let {
            onStarted(it)
            model.onStartedHandled()
        }
    }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        model.onPermissions(context.granted(Manifest.permission.RECORD_AUDIO), context.granted(Manifest.permission.CAMERA))
    }
    val media = state.media
    fun checkEnvironment() {
        val needed = buildList {
            add(Manifest.permission.RECORD_AUDIO)
            if (media == InterviewMedia.VIDEO) add(Manifest.permission.CAMERA)
        }
        val missing = needed.filterNot(context::granted)
        if (missing.isEmpty()) {
            model.onPermissions(context.granted(Manifest.permission.RECORD_AUDIO), context.granted(Manifest.permission.CAMERA))
        } else {
            launcher.launch(missing.toTypedArray())
        }
    }
    // 처음 들어올 때와 영상/음성을 바꿀 때 점검한다.
    LaunchedEffect(media) { checkEnvironment() }

    InterviewSetupScreen(
        state = state.copy(userName = userName),
        actions = InterviewSetupActions(
            onSelectResume = model::selectResume,
            onJobRoleChange = model::setJobRole,
            onModeChange = model::setMode,
            onMediaChange = model::setMedia,
            onLengthChange = model::setLength,
            onFollowUpChange = model::setFollowUp,
            onRetryEnvironment = ::checkEnvironment,
            onTestRecording = model::testRecording,
            onStart = model::start,
            onHome = onHome,
            onBack = onBack,
            onNavigate = onNavigate,
        ),
    )
}

/**
 * 면접방. 마이크 권한은 답변을 시작할 때 확인한다(설정 화면을 거치지 않는 "이 질문 다시 연습하기"도 있어서).
 * 뒤로 가기·종료 버튼은 확인 창을 거쳐 [InterviewRoomViewModel.finishEarly]를 부른다.
 */
@Composable
fun InterviewRoomRoute(
    sessionId: String,
    onViewReport: (sessionId: String) -> Unit,
    onExit: () -> Unit,
) {
    val model: InterviewRoomViewModel = koinViewModel(parameters = { parametersOf(sessionId) })
    val state by model.uiState.collectAsStateWithLifecycle()
    var confirmExit by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) model.startAnswer() else model.onMicDenied()
    }
    val phoneMicLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        model.onMicPermission(ok)
        if (!ok) model.onMicDenied()
    }
    // 전화면접은 버튼 없이 바로 듣기 시작하므로 방에 들어오면서 마이크 권한을 미리 받는다.
    LaunchedEffect(state.phoneCall) {
        if (state.phoneCall) {
            if (context.granted(Manifest.permission.RECORD_AUDIO)) model.onMicPermission(true)
            else phoneMicLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }
    // 면접 중에는 화면이 꺼지지 않게 한다.
    val view = LocalView.current
    LaunchedEffect(view) { view.keepScreenOn = true }
    androidx.compose.runtime.DisposableEffect(view) { onDispose { view.keepScreenOn = false } }

    if (state.error != null) {
        BackHandler(onBack = onExit)
        InterviewRoomErrorScreen(state.error.orEmpty(), state.errorRetryable, model::retryConnection, onExit)
        return
    }
    BackHandler(state.phase != RoomPhase.FINISHED) { confirmExit = true }
    if (confirmExit) {
        AlertDialog(
            onDismissRequest = { confirmExit = false },
            title = { Text("면접을 종료할까요?") },
            text = { Text("지금까지 답한 내용으로 리포트를 만들어요.") },
            dismissButton = {
                TextButton(onClick = { confirmExit = false; model.finishEarly() }) {
                    Text("면접 종료", color = AppTheme.colors.error)
                }
            },
            confirmButton = { AppButton("계속하기", { confirmExit = false }, fullWidth = false) },
        )
    }
    InterviewRoomScreen(
        state = state,
        actions = InterviewRoomActions(
            onStartAnswer = {
                if (context.granted(Manifest.permission.RECORD_AUDIO)) { model.onMicPermission(true); model.startAnswer() } else micLauncher.launch(Manifest.permission.RECORD_AUDIO)
            },
            onEndAnswer = model::endAnswer,
            onPause = model::pause,
            onReplay = model::replay,
            onFinish = { confirmExit = true },
            // 답한 내용이 없으면 리포트를 만들 수 없으니 홈으로 보낸다.
            onViewReport = { if (state.hasAnswer) onViewReport(sessionId) else onExit() },
        ),
    )
}

/** 면접을 이어갈 수 없을 때의 화면. 다시 연결할 수 있는 오류면 "다시 연결"을 함께 보인다. */
@Composable
fun InterviewRoomErrorScreen(message: String, retryable: Boolean, onRetry: () -> Unit, onExit: () -> Unit) {
    AppScaffold("면접을 이어갈 수 없어요", onBack = onExit) {
        Text(message, style = AppTheme.typography.body, color = AppTheme.colors.textPrimary)
        if (retryable) AppButton("다시 연결", onRetry)
        AppButton("홈으로", onExit, variant = if (retryable) AppButtonVariant.Secondary else AppButtonVariant.Primary)
    }
}
