package moe.misakachan.chapssalddeok.presentation.phone

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import moe.misakachan.chapssalddeok.data.phone.CallReadiness
import moe.misakachan.chapssalddeok.presentation.resume.ResumeViewModel
import moe.misakachan.chapssalddeok.ui.component.layout.AppNavDestination
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

/**
 * 전화면접 예약 화면과 [PhoneScheduleViewModel]을 잇는다. 화면이 다시 보일 때마다 목록과 이력서를 새로 불러온다.
 * 전화가 울리는 데 필요한 기기 설정이 꺼져 있으면 예약 전에 [onCallSetup]으로 설정 화면에 보낸다.
 * [pendingScheduleId]는 예약 알림을 눌러 들어온 예약으로, 면접을 시작한 뒤 [onPendingHandled]를 부르고 [onStarted]로 면접방에 간다.
 */
@Composable
fun PhoneScheduleRoute(
    userName: String,
    pendingScheduleId: String?,
    onPendingHandled: () -> Unit,
    onStarted: (sessionId: String) -> Unit,
    onNavigate: (AppNavDestination) -> Unit,
    onCallSetup: () -> Unit = {},
    viewModel: PhoneScheduleViewModel = koinViewModel(),
    resumeModel: ResumeViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val resumes by resumeModel.uiState.collectAsStateWithLifecycle()
    val readiness: CallReadiness = koinInject()
    var callSetupNeeded by remember { mutableStateOf(false) }
    var booking by rememberSaveable { mutableStateOf(false) }
    var cancelling by remember { mutableStateOf<PhoneScheduleItem?>(null) }
    val openBooking = { viewModel.clearBookingError(); booking = true }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refresh()
        resumeModel.refresh()
        callSetupNeeded = readiness.missingRequired().isNotEmpty()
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
        (if (userName.isNotBlank()) state.copy(userName = userName) else state).copy(callSetupNeeded = callSetupNeeded),
        PhoneScheduleActions(
            // 전화가 울릴 수 없는 상태에서는 예약을 만들기 전에 설정부터 켜게 한다.
            onAdd = { if (callSetupNeeded) onCallSetup() else openBooking() },
            onCallSetup = onCallSetup,
            onCancel = { cancelling = it },
            onRetry = viewModel::refresh,
            onNavigate = onNavigate,
        ),
    )
}
