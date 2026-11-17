package moe.misakachan.chapssalddeok.ui.component.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.component.AppIcon
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

/** 하단 바 항목 하나(아이콘 위, 글자 아래). 고른 항목은 주황색과 옅은 바탕. */
@Composable
private fun RowScopeItem(item: AppNavItem, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val colors = AppTheme.colors
    val tint = if (selected) colors.primary else colors.textSecondary
    Column(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) colors.primarySoft else colors.surface)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        AppIcon(item.destination.icon, tint = tint, size = 24.dp)
        Text(item.label, style = AppTheme.typography.caption, color = tint)
    }
}

/** 폰용 하단 내비게이션 바. */
@Composable
fun AppBottomNavigationBar(
    selected: AppNavDestination,
    onSelect: (AppNavDestination) -> Unit,
    modifier: Modifier = Modifier,
    items: List<AppNavItem> = rememberNavigationItems(),
) {
    val colors = AppTheme.colors
    Row(
        modifier
            .fillMaxWidth()
            .background(colors.surface)
            .border(1.dp, colors.border)
            .navigationBarsPadding()
            .height(AppTheme.dimens.navBarHeight)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items.forEach { item ->
            RowScopeItem(item, item.destination == selected, { onSelect(item.destination) }, Modifier.weight(1f))
        }
    }
}

/** 폰 화면 틀: 본문 + 하단 내비게이션 바. */
@Composable
fun PhoneNavigationShell(
    selected: AppNavDestination,
    onSelect: (AppNavDestination) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(modifier.fillMaxSize().background(AppTheme.colors.background).statusBarsPadding()) {
        moe.misakachan.chapssalddeok.ui.component.AppButton(
            "설정", LocalSampleSettings.current, variant = moe.misakachan.chapssalddeok.ui.component.AppButtonVariant.Text,
            fullWidth = false)
        Box(Modifier.weight(1f).fillMaxWidth()) { content() }
        AppBottomNavigationBar(selected, onSelect)
    }
}
