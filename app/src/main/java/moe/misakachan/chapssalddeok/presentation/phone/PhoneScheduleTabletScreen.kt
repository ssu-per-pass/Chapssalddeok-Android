package moe.misakachan.chapssalddeok.presentation.phone

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.component.AppBadge
import moe.misakachan.chapssalddeok.ui.component.AppButton
import moe.misakachan.chapssalddeok.ui.component.AppCard
import moe.misakachan.chapssalddeok.ui.component.AppCardHeader
import moe.misakachan.chapssalddeok.ui.component.AppCardStyle
import moe.misakachan.chapssalddeok.ui.component.AppIcons
import moe.misakachan.chapssalddeok.ui.component.AppInfoBanner
import moe.misakachan.chapssalddeok.ui.component.AppPage
import moe.misakachan.chapssalddeok.ui.component.AppPageHeader
import moe.misakachan.chapssalddeok.ui.component.AppTone
import moe.misakachan.chapssalddeok.ui.component.EmptyState
import moe.misakachan.chapssalddeok.ui.component.MascotFace
import moe.misakachan.chapssalddeok.ui.component.layout.AppNavDestination
import moe.misakachan.chapssalddeok.ui.component.layout.StandardSidebarFooter
import moe.misakachan.chapssalddeok.ui.component.layout.TabletNavigationShell
import moe.misakachan.chapssalddeok.ui.preview.PreviewTablet
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

/** 태블릿·폴더블 전화면접 예약: 왼쪽 안내와 새 예약 버튼, 오른쪽 예약 목록. 시안이 없어서 공통 컴포넌트로 구성한 임시 화면이다. */
@Composable
fun PhoneScheduleTabletScreen(state: PhoneScheduleUiState, actions: PhoneScheduleActions) {
    TabletNavigationShell(
        selected = AppNavDestination.Phone,
        onSelect = actions.onNavigate,
        sidebarFooter = { StandardSidebarFooter(state.userName) },
    ) {
        AppPage {
            AppPageHeader(
                title = "전화처럼 걸려오는 면접",
                eyebrow = "PHONE INTERVIEW",
                subtitle = "정해둔 시각에 알람이 울리고, 받으면 면접이 시작돼요.",
                trailing = { AppBadge("예약 ${state.schedules.size}/${PhoneScheduleUiState.MAX_SCHEDULES}") },
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.Top) {
                AppCard(Modifier.weight(1f), style = AppCardStyle.Highlight, spacing = 14.dp) {
                    AppCardHeader("새 예약")
                    AppInfoBanner(PHONE_SCHEDULE_GUIDE, icon = AppIcons.NavPhone, tone = AppTone.Primary)
                    AppButton("새 예약 만들기", actions.onAdd, enabled = state.canAdd)
                }
                Column(Modifier.weight(1.4f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CallSetupNotice(state, actions.onCallSetup)
                    PhoneScheduleLoadStatus(state, actions.onRetry)
                    if (state.showEmpty) {
                        AppCard { EmptyState("예약된 전화 면접이 없어요.", face = MascotFace.Calm) }
                    }
                    state.schedules.forEach { PhoneScheduleCard(it, onCancel = { actions.onCancel(it) }) }
                }
            }
        }
    }
}

@PreviewTablet
@Composable
private fun PhoneScheduleTabletPreview() {
    ChapssalddeokTheme(AppFormFactor.Tablet) { PhoneScheduleTabletScreen(samplePhoneScheduleState, PhoneScheduleActions()) }
}

@PreviewTablet
@Composable
private fun PhoneScheduleTabletEmptyPreview() {
    ChapssalddeokTheme(AppFormFactor.Tablet) { PhoneScheduleTabletScreen(emptyPhoneScheduleState, PhoneScheduleActions()) }
}
