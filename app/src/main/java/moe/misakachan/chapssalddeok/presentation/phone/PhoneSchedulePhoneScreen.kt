package moe.misakachan.chapssalddeok.presentation.phone

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.component.AppBadge
import moe.misakachan.chapssalddeok.ui.component.AppButton
import moe.misakachan.chapssalddeok.ui.component.AppCard
import moe.misakachan.chapssalddeok.ui.component.AppCardStyle
import moe.misakachan.chapssalddeok.ui.component.AppIcons
import moe.misakachan.chapssalddeok.ui.component.AppInfoBanner
import moe.misakachan.chapssalddeok.ui.component.AppPage
import moe.misakachan.chapssalddeok.ui.component.AppPageHeader
import moe.misakachan.chapssalddeok.ui.component.AppTone
import moe.misakachan.chapssalddeok.ui.component.EmptyState
import moe.misakachan.chapssalddeok.ui.component.MascotFace
import moe.misakachan.chapssalddeok.ui.component.layout.AppNavDestination
import moe.misakachan.chapssalddeok.ui.component.layout.PhoneNavigationShell
import moe.misakachan.chapssalddeok.ui.preview.PreviewPhone
import moe.misakachan.chapssalddeok.ui.preview.PhonePreviewFrame
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

/** 폰 전화면접 예약: 안내와 새 예약 버튼 아래에 예약 목록을 세로로 쌓는다. 시안이 없어서 공통 컴포넌트로 구성한 임시 화면이다. */
@Composable
fun PhoneSchedulePhoneScreen(state: PhoneScheduleUiState, actions: PhoneScheduleActions) {
    PhoneNavigationShell(selected = AppNavDestination.Phone, onSelect = actions.onNavigate) {
        AppPage {
            AppPageHeader(
                title = "전화면접 예약",
                subtitle = "예약한 시각에 알림이 울려요.",
                trailing = { AppBadge("${state.schedules.size}/${PhoneScheduleUiState.MAX_SCHEDULES}") },
            )
            AppCard(style = AppCardStyle.Highlight, spacing = 12.dp) {
                AppInfoBanner(
                    PHONE_SCHEDULE_GUIDE,
                    icon = AppIcons.NavPhone,
                    tone = AppTone.Neutral,
                )
                AppButton("새 예약 만들기", actions.onAdd, enabled = state.canAdd)
            }
            PhoneScheduleLoadStatus(state, actions.onRetry)
            if (state.showEmpty) AppCard { EmptyState("예약된 전화 면접이 없어요.", face = MascotFace.Calm) }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                state.schedules.forEach { PhoneScheduleCard(it, onCancel = { actions.onCancel(it) }) }
            }
        }
    }
}

@PreviewPhone
@Composable
private fun PhoneSchedulePhonePreview() {
    ChapssalddeokTheme(AppFormFactor.Phone) { PhonePreviewFrame { PhoneSchedulePhoneScreen(samplePhoneScheduleState, PhoneScheduleActions()) } }
}

@PreviewPhone
@Composable
private fun PhoneSchedulePhoneEmptyPreview() {
    ChapssalddeokTheme(AppFormFactor.Phone) { PhonePreviewFrame { PhoneSchedulePhoneScreen(emptyPhoneScheduleState, PhoneScheduleActions()) } }
}
