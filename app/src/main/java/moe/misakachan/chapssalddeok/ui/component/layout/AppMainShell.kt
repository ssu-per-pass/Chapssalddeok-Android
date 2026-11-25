package moe.misakachan.chapssalddeok.ui.component.layout

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable

/**
 * 태블릿 사이드바 아래쪽 기본 내용(일정 안내 카드 + 내 정보 카드).
 * 모든 태블릿 화면이 같은 모양을 쓰므로 여기서 한 번만 정의한다.
 *
 * @param userName 내 정보 카드에 보이는 이름(이니셜도 여기서 따온다)
 */
@Composable
fun ColumnScope.StandardSidebarFooter(
    userName: String,
    status: String = LocalProfileStatus.current,
    onSchedule: () -> Unit = LocalSampleSchedule.current,
    profileSelected: Boolean = false,
    settingsSelected: Boolean = false,
) {
    AppSidebarPromoCard(
        title = "면접 일정, 한눈에",
        description = "다가오는 면접 일정을 캘린더에서 확인하세요.",
        actionLabel = "캘린더 확인하기",
        onAction = onSchedule,
    )
    AppSidebarItem("설정", moe.misakachan.chapssalddeok.ui.component.AppIcons.Settings, settingsSelected, LocalSampleSettings.current)
    AppProfileCard(
        name = userName.ifBlank { "나" },
        status = status,
        selected = profileSelected,
        onClick = LocalSampleProfile.current,
    )
}
