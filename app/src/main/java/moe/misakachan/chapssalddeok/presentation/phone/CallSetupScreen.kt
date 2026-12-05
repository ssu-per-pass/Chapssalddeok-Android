package moe.misakachan.chapssalddeok.presentation.phone

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.data.phone.CallRequirement
import moe.misakachan.chapssalddeok.ui.component.AppBadge
import moe.misakachan.chapssalddeok.ui.component.AppButton
import moe.misakachan.chapssalddeok.ui.component.AppButtonSize
import moe.misakachan.chapssalddeok.ui.component.AppTone
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

/** 전화면접 준비 항목 하나. [granted]가 true면 이미 켜져 있다. */
data class CallSetupItem(val requirement: CallRequirement, val title: String, val description: String, val granted: Boolean)

data class CallSetupUiState(val items: List<CallSetupItem> = emptyList()) {
    /** 필수 항목이 모두 켜졌는가. 켜져야 '완료'로 넘어갈 수 있다. */
    val ready: Boolean get() = items.none { it.requirement.required && !it.granted }
}

data class CallSetupActions(
    val onEnable: (CallRequirement) -> Unit = {},
    val onDone: () -> Unit = {},
)

/** 화면 종류에 맞는 전화면접 준비 화면을 고른다. 태블릿·폰은 파일이 따로이고 같은 상태와 동작을 받는다. */
@Composable
fun CallSetupScreen(state: CallSetupUiState, actions: CallSetupActions = CallSetupActions()) {
    when (AppTheme.formFactor) {
        AppFormFactor.Tablet -> CallSetupTabletScreen(state, actions)
        AppFormFactor.Phone -> CallSetupPhoneScreen(state, actions)
    }
}

internal fun callSetupItems(granted: (CallRequirement) -> Boolean): List<CallSetupItem> = listOf(
    CallSetupItem(CallRequirement.NOTIFICATIONS, "알림 허용", "전화가 걸려 왔다는 걸 알려주려면 알림이 켜져 있어야 해요.", granted(CallRequirement.NOTIFICATIONS)),
    CallSetupItem(CallRequirement.FULL_SCREEN, "잠금 화면에서 전화 화면 열기", "화면이 꺼져 있어도 전화 화면이 바로 뜨도록 허용해요.", granted(CallRequirement.FULL_SCREEN)),
    CallSetupItem(CallRequirement.BATTERY, "배터리 최적화에서 제외 (권장)", "절전 모드에서도 정해진 시각에 전화가 오도록 도와요.", granted(CallRequirement.BATTERY)),
)

internal const val CALL_SETUP_TITLE = "전화면접을 받을 준비를 해볼까요?"
internal const val CALL_SETUP_SUBTITLE = "예약한 시각에 진짜 전화처럼 울려요. 아래 설정이 꺼져 있으면 전화가 오지 않을 수 있어요."

/** 준비 항목 한 줄: 제목·설명, 상태 배지, 꺼져 있으면 '켜기' 버튼. */
@Composable
internal fun CallSetupRow(item: CallSetupItem, onEnable: () -> Unit, modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    Row(
        modifier
            .fillMaxWidth()
            .background(colors.surface, RoundedCornerShape(AppTheme.dimens.controlRadius + 4.dp))
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(item.title, style = AppTheme.typography.bodyStrong, color = colors.textPrimary)
            Text(item.description, style = AppTheme.typography.caption, color = colors.textSecondary)
        }
        if (item.granted) {
            AppBadge("켜짐", tone = AppTone.Success)
        } else {
            AppButton("켜기", onEnable, size = AppButtonSize.Small, fullWidth = false)
        }
    }
}

internal val sampleCallSetupState = CallSetupUiState(callSetupItems { it == CallRequirement.NOTIFICATIONS })
internal val readyCallSetupState = CallSetupUiState(callSetupItems { true })
