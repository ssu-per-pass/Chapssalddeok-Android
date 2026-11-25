package moe.misakachan.chapssalddeok.presentation.phone

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import moe.misakachan.chapssalddeok.domain.settings.SettingsRepository
import moe.misakachan.chapssalddeok.presentation.resume.ResumeViewModel
import moe.misakachan.chapssalddeok.ui.component.layout.AppNavDestination
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

/**
 * 전화면접 예약 화면과 [PhoneScheduleViewModel]을 잇는다. 화면이 다시 보일 때마다 목록과 이력서를 새로 불러온다.
 * 새 예약을 시작할 때 알림 권한(API 33+)을 한 번 요청한다(거절해도 예약은 만들 수 있다).
 * [pendingScheduleId]는 예약 알림을 눌러 들어온 예약으로, 면접을 시작한 뒤 [onPendingHandled]를 부르고 [onStarted]로 면접방에 간다.
 */
@Composable
fun PhoneScheduleRoute(
    userName: String,
    pendingScheduleId: String?,
    onPendingHandled: () -> Unit,
    onStarted: (sessionId: String) -> Unit,
    onNavigate: (AppNavDestination) -> Unit,
    viewModel: PhoneScheduleViewModel = koinViewModel(),
    resumeModel: ResumeViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val resumes by resumeModel.uiState.collectAsStateWithLifecycle()
    val settings: SettingsRepository = koinInject()
    val context = LocalContext.current
    var booking by rememberSaveable { mutableStateOf(false) }
    var cancelling by remember { mutableStateOf<PhoneScheduleItem?>(null) }
    val openBooking = { viewModel.clearBookingError(); booking = true }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { openBooking() }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refresh()
        resumeModel.refresh()
    }
    LaunchedEffect(pendingScheduleId) {
        if (pendingScheduleId != null) {
            viewModel.startFromAlarm(pendingScheduleId)
            onPendingHandled()
        }
    }
    LaunchedEffect(state.startedSessionId) {
        state.startedSessionId?.let {
            onStarted(it)
            viewModel.onStartedHandled()
        }
    }
    LaunchedEffect(state.booked) {
        if (state.booked) {
            booking = false
            viewModel.onBookedHandled()
        }
    }

    if (booking) {
        PhoneBookingDialog(
            resumes = resumes.resumes,
            defaultRole = state.defaultRole,
            saving = state.saving,
            error = state.bookingError,
            onDismiss = { booking = false; viewModel.clearBookingError() },
            onConfirm = viewModel::create,
        )
    }
    cancelling?.let { item ->
        PhoneCancelDialog(item, onKeep = { cancelling = null }, onCancel = { cancelling = null; viewModel.cancel(item) })
    }
    PhoneScheduleScreen(
        if (userName.isNotBlank()) state.copy(userName = userName) else state,
        PhoneScheduleActions(
            onAdd = {
                val needsPermission = Build.VERSION.SDK_INT >= 33 && settings.scheduleAlerts.value &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                if (needsPermission) permission.launch(Manifest.permission.POST_NOTIFICATIONS) else openBooking()
            },
            onCancel = { cancelling = it },
            onRetry = viewModel::refresh,
            onNavigate = onNavigate,
        ),
    )
}
