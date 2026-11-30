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
import moe.misakachan.chapssalddeok.ui.component.AppInfoBanner
import moe.misakachan.chapssalddeok.ui.component.AppLoadingIndicator
import moe.misakachan.chapssalddeok.ui.component.AppTone
import moe.misakachan.chapssalddeok.ui.component.layout.AppNavDestination
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

/** 서버에 저장된 대기 중 예약. [scheduledAt]은 기기 시간대로 이미 읽기 좋게 만든 글이다. 알람은 앱(AlarmManager)이 직접 울린다. */
data class PhoneScheduleItem(val id: String, val scheduledAt: String, val jobRole: String)

/**
 * [loading]은 목록을 불러오는 중, [error]는 마지막 불러오기·취소·시작 실패 이유(한국어).
 * [saving]·[bookingError]·[booked]는 예약 창, [starting]·[startedSessionId]는 알림에서 면접을 시작하는 흐름이다.
 */
data class PhoneScheduleUiState(
    val schedules: List<PhoneScheduleItem> = emptyList(),
    val userName: String = "",
    /** 프로필의 지원 직무. 예약 창의 직무 기본값. */
    val defaultRole: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val saving: Boolean = false,
    val bookingError: String? = null,
    val booked: Boolean = false,
    val cancellingId: String? = null,
    val starting: Boolean = false,
    val startedSessionId: String? = null,
    /** 전화가 울리는 데 필요한 기기 설정(알림·잠금 화면 표시)이 꺼져 있다. 켜기 전에는 예약을 만들지 못하게 안내한다. */
    val callSetupNeeded: Boolean = false,
) {
    val canAdd: Boolean get() = schedules.size < MAX_SCHEDULES

    companion object {
        const val MAX_SCHEDULES = moe.misakachan.chapssalddeok.domain.phone.MAX_SCHEDULES
    }
}

data class PhoneScheduleActions(
    val onAdd: () -> Unit = {},
    val onCancel: (PhoneScheduleItem) -> Unit = {},
    val onRetry: () -> Unit = {},
    val onCallSetup: () -> Unit = {},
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

internal const val PHONE_SCHEDULE_GUIDE = "정해둔 시각에 면접관이 진짜 전화처럼 걸어와요. 받으면 바로 면접이 시작돼요. 예약은 1분 뒤부터 30일 안, 최대 10개까지 만들 수 있어요."

/** 불러오는 중이면 진행 표시, 실패했으면 이유와 '다시 시도'를 보여 준다. 둘 다 아니면 아무것도 그리지 않는다. */
@Composable
internal fun PhoneScheduleLoadStatus(state: PhoneScheduleUiState, onRetry: () -> Unit) {
    if (state.error != null) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.Start) {
            AppInfoBanner(state.error, tone = AppTone.Error)
            AppButton("다시 시도", onRetry, variant = AppButtonVariant.Text, size = AppButtonSize.Small, fullWidth = false)
        }
    } else if (state.loading || state.starting) {
        AppLoadingIndicator()
    }
}

/** 전화가 오는 데 필요한 설정이 꺼져 있으면 알려 주고 설정 화면으로 보내는 배너. */
@Composable
internal fun CallSetupNotice(state: PhoneScheduleUiState, onCallSetup: () -> Unit) {
    if (!state.callSetupNeeded) return
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.Start) {
        AppInfoBanner("알림이나 잠금 화면 표시가 꺼져 있으면 전화가 오지 않아요.", title = "전화를 받으려면 설정이 필요해요", tone = AppTone.Warning)
        AppButton("설정하기", onCallSetup, size = AppButtonSize.Small, fullWidth = false)
    }
}

/** 목록이 비어 보여도 되는 때(불러오기가 끝났고 오류가 없을 때). */
internal val PhoneScheduleUiState.showEmpty: Boolean get() = schedules.isEmpty() && !loading && !starting && error == null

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

// 프리뷰·디버그(FigmaStates) 전용 예시 데이터. 운영 경로에서는 쓰지 않는다.
internal val samplePhoneScheduleState = PhoneScheduleUiState(
    listOf(
        PhoneScheduleItem("1", "10월 26일 오후 7:00", "안드로이드 개발"),
        PhoneScheduleItem("2", "10월 30일 오후 8:30", "백엔드 개발"),
    ),
    userName = "건우",
)

internal val emptyPhoneScheduleState = PhoneScheduleUiState(userName = "건우")
