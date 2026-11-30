package moe.misakachan.chapssalddeok.presentation.phone

import android.Manifest
import android.content.Context
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import moe.misakachan.chapssalddeok.data.phone.CallReadiness
import moe.misakachan.chapssalddeok.data.phone.CallRequirement
import org.koin.compose.koinInject

/**
 * 전화면접 준비 화면과 기기 설정 상태([CallReadiness])를 잇는다. 설정 화면에 다녀올 때마다 상태를 다시 읽는다.
 * 알림은 안드로이드 13+에서 먼저 권한 창을 띄우고, 거절되거나 이미 막혀 있으면 앱의 알림 설정 화면으로 보낸다.
 * [onDone]은 완료 버튼(필수 항목이 모두 켜졌을 때)에서 부르고, 그때 '처음 안내를 보여 줬다'고 기억한다.
 */
@Composable
fun CallSetupRoute(onDone: () -> Unit, readiness: CallReadiness = koinInject()) {
    val context = LocalContext.current
    var refresh by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { refresh++ }
    val state = remember(refresh) { CallSetupUiState(callSetupItems(readiness::isGranted)) }
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) openSettings(context, readiness, CallRequirement.NOTIFICATIONS)
        refresh++
    }
    CallSetupScreen(
        state,
        CallSetupActions(
            onEnable = { requirement ->
                if (requirement == CallRequirement.NOTIFICATIONS && Build.VERSION.SDK_INT >= 33) {
                    notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    openSettings(context, readiness, requirement)
                }
            },
            onDone = {
                readiness.markIntroShown()
                onDone()
            },
        ),
    )
}

private fun openSettings(context: Context, readiness: CallReadiness, requirement: CallRequirement) {
    runCatching { context.startActivity(readiness.settingsIntent(requirement)) }
}
