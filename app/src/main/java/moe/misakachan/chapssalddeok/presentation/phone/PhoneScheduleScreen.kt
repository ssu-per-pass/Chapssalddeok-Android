package moe.misakachan.chapssalddeok.presentation.phone

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.component.AppBadge
import moe.misakachan.chapssalddeok.ui.component.AppBadgeShape
import moe.misakachan.chapssalddeok.ui.component.AppButton
import moe.misakachan.chapssalddeok.ui.component.AppButtonSize
import moe.misakachan.chapssalddeok.ui.component.AppButtonVariant
import moe.misakachan.chapssalddeok.ui.component.AppCard
import moe.misakachan.chapssalddeok.ui.component.AppIcon
import moe.misakachan.chapssalddeok.ui.component.AppIcons
import moe.misakachan.chapssalddeok.ui.component.AppTone
import moe.misakachan.chapssalddeok.ui.component.layout.AppNavDestination
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

/** `POST /phone-schedules`로 저장하는 예약. 알람은 앱(AlarmManager)이 직접 울린다. */
data class PhoneScheduleItem(val id: String, val scheduledAt: String, val jobRole: String)

data class PhoneScheduleUiState(val schedules: List<PhoneScheduleItem> = emptyList(), val userName: String = "") {
    val canAdd: Boolean get() = schedules.size < MAX_SCHEDULES

    companion object {
        const val MAX_SCHEDULES = 10
    }
}

data class PhoneScheduleActions(
    val onAdd: () -> Unit = {},
    val onCancel: (PhoneScheduleItem) -> Unit = {},
    val onNavigate: (AppNavDestination) -> Unit = {},
)

/** 화면 종류에 맞는 전화 면접 예약 화면을 고른다. 태블릿·폰은 파일이 따로이고 같은 상태와 동작을 받는다. */
@Composable
fun PhoneScheduleScreen(state: PhoneScheduleUiState, actions: PhoneScheduleActions = PhoneScheduleActions()) {
    when (AppTheme.formFactor) {
        AppFormFactor.Tablet -> PhoneScheduleTabletScreen(state, actions)
        AppFormFactor.Phone -> PhoneSchedulePhoneScreen(state, actions)
    }
}

internal const val PHONE_SCHEDULE_GUIDE = "정해둔 시각에 면접관이 전화를 걸어와요. 예약은 1분 뒤부터 30일 안, 최대 10개까지 만들 수 있어요."

/** 예약 한 줄 카드(두 화면 공통). */
@Composable
internal fun PhoneScheduleCard(item: PhoneScheduleItem, onCancel: () -> Unit, modifier: Modifier = Modifier) {
    AppCard(modifier, padding = 16.dp) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Column(
                Modifier.size(48.dp).background(AppTheme.colors.primarySoft, RoundedCornerShape(14.dp)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) { AppIcon(AppIcons.NavPhone, tint = AppTheme.colors.primary) }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(item.scheduledAt, style = AppTheme.typography.bodyStrong, color = AppTheme.colors.textPrimary)
                Text(item.jobRole, style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
            }
            AppBadge("예약됨", tone = AppTone.Primary, shape = AppBadgeShape.Pill)
            AppButton("취소", onCancel, variant = AppButtonVariant.Text, size = AppButtonSize.Small, fullWidth = false)
        }
    }
}

internal val samplePhoneScheduleState = PhoneScheduleUiState(
    listOf(
        PhoneScheduleItem("1", "10월 26일 오후 7:00", "안드로이드 개발"),
        PhoneScheduleItem("2", "10월 30일 오후 8:30", "백엔드 개발"),
    ),
    userName = "건우",
)

internal val emptyPhoneScheduleState = PhoneScheduleUiState(userName = "건우")
