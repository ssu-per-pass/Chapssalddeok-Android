package moe.misakachan.chapssalddeok.ui.component.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.R
import moe.misakachan.chapssalddeok.ui.component.AppButton
import moe.misakachan.chapssalddeok.ui.component.AppButtonSize
import moe.misakachan.chapssalddeok.ui.component.AppButtonVariant
import moe.misakachan.chapssalddeok.ui.component.AppIcon
import moe.misakachan.chapssalddeok.ui.component.AppIcons
import moe.misakachan.chapssalddeok.ui.component.AppLogo
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

/** 사이드바 항목 하나. 고른 항목은 옅은 주황 바탕에 주황 굵은 글씨. */
@Composable
fun AppSidebarItem(
    label: String,
    icon: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val tint = if (selected) colors.primary else colors.textSecondary
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) colors.primarySoft else colors.surface)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AppIcon(icon, tint = tint, size = 22.dp)
        Text(label, style = if (selected) AppTheme.typography.bodyStrong else AppTheme.typography.body, color = tint)
    }
}

/** 사이드바 아래 일정 안내 카드(예: '면접 일정, 한눈에'). */
@Composable
fun AppSidebarPromoCard(
    title: String,
    description: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxWidth().background(AppTheme.colors.surfaceSoft, RoundedCornerShape(16.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(title, style = AppTheme.typography.bodyStrong.copy(fontSize = AppTheme.typography.bodySmall.fontSize), color = AppTheme.colors.textPrimary)
        Text(description, style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
        AppButton(actionLabel, onAction, Modifier.padding(top = 4.dp), variant = AppButtonVariant.Soft, size = AppButtonSize.Small)
    }
}

/** 사이드바 맨 아래 내 정보 카드(이니셜 동그라미 + 이름 + 상태). */
@Composable
fun AppProfileCard(name: String, status: String, modifier: Modifier = Modifier, selected: Boolean = false, onClick: (() -> Unit)? = null) {
    val colors = AppTheme.colors
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) colors.primarySoft else colors.surface, shape)
            .border(1.dp, if (selected) colors.primaryBorder else colors.border, shape)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(36.dp).background(colors.primarySoft, CircleShape), contentAlignment = Alignment.Center) {
            Text(name.take(1), style = AppTheme.typography.bodyStrong, color = colors.primary)
        }
        Column {
            Text(name, style = AppTheme.typography.bodyStrong.copy(fontSize = AppTheme.typography.bodySmall.fontSize), color = colors.textPrimary)
            Text(status, style = AppTheme.typography.caption, color = colors.textSecondary)
        }
    }
}

/**
 * 태블릿·폴더블(펼침)용 왼쪽 사이드바. 위에서부터 로고, 내비게이션 항목, 빈 공간, [footer], 설정.
 *
 * @param footer 항목 아래 빈 공간 뒤에 놓는 내용(일정 카드, 프로필 카드 등)
 * @param onSettings 설정 항목을 누르면. null이면 설정 항목을 숨긴다
 */
@Composable
fun AppSidebar(
    selected: AppNavDestination?,
    onSelect: (AppNavDestination) -> Unit,
    modifier: Modifier = Modifier,
    items: List<AppNavItem> = rememberNavigationItems(),
    onSettings: (() -> Unit)? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val colors = AppTheme.colors
    Column(
        modifier
            .width(AppTheme.dimens.sidebarWidth)
            .fillMaxHeight()
            .background(colors.surface)
            .border(1.dp, colors.border)
            .padding(horizontal = 20.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AppLogo(Modifier.padding(bottom = 28.dp), showTagline = true)
        items.forEach { item ->
            AppSidebarItem(item.label, item.destination.icon, item.destination == selected, { onSelect(item.destination) })
        }
        Spacer(Modifier.weight(1f))
        footer?.invoke(this)
        if (onSettings != null && footer == null) {
            AppSidebarItem(stringResource(R.string.nav_settings), AppIcons.Settings, selected = false, onClick = onSettings)
        }
    }
}

/** 태블릿·폴더블 화면 틀: 왼쪽 사이드바 + 오른쪽 본문. */
@Composable
fun TabletNavigationShell(
    selected: AppNavDestination?,
    onSelect: (AppNavDestination) -> Unit,
    modifier: Modifier = Modifier,
    onSettings: (() -> Unit)? = null,
    sidebarFooter: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Row(modifier.fillMaxSize().background(AppTheme.colors.background).statusBarsPadding().navigationBarsPadding()) {
        AppSidebar(selected, onSelect, onSettings = onSettings ?: LocalSampleSettings.current, footer = sidebarFooter)
        Box(Modifier.weight(1f).fillMaxHeight()) { content() }
    }
}
