package moe.misakachan.chapssalddeok.ui.component.layout

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

/**
 * 화면 종류에 맞는 내비게이션 틀을 고른다. 폰은 하단 바([PhoneNavigationShell]),
 * 태블릿·폴더블(펼침)은 왼쪽 사이드바([TabletNavigationShell]).
 *
 * @param sidebarFooter 사이드바(태블릿)에서만 보이는 아래쪽 내용
 * @param onSettings 설정 항목(태블릿 사이드바)을 눌렀을 때
 */
@Composable
fun AppNavigationShell(
    selected: AppNavDestination,
    onSelect: (AppNavDestination) -> Unit,
    modifier: Modifier = Modifier,
    onSettings: (() -> Unit)? = null,
    sidebarFooter: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    when (AppTheme.formFactor) {
        AppFormFactor.Phone -> PhoneNavigationShell(selected, onSelect, modifier, content)
        AppFormFactor.Tablet -> TabletNavigationShell(selected, onSelect, modifier, onSettings, sidebarFooter, content)
    }
}
