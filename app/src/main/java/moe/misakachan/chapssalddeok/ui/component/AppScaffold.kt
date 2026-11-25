package moe.misakachan.chapssalddeok.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.R
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

/**
 * 페이지 본문 틀: 화면 종류별 바깥 여백을 주고, 태블릿에서는 너무 넓어지지 않게 가운데로 모은다.
 * 내비게이션 틀([moe.misakachan.chapssalddeok.ui.component.layout.AppNavigationShell]) 안에서 화면마다 쓴다.
 *
 * @param scrollable true면 세로로 스크롤된다
 */
@Composable
fun AppPage(
    modifier: Modifier = Modifier,
    scrollable: Boolean = true,
    scrollKey: Any? = null,
    pageScrollState: androidx.compose.foundation.ScrollState = rememberScrollState(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val dimens = AppTheme.dimens
    val scrollState = pageScrollState
    val previousScrollKey = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(scrollKey) }
    androidx.compose.runtime.LaunchedEffect(scrollKey) {
        if (previousScrollKey.value != scrollKey) {
            scrollState.scrollTo(0)
            previousScrollKey.value = scrollKey
        }
    }
    Box(modifier.fillMaxSize().background(AppTheme.colors.background), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier
                .widthIn(max = if (dimens.contentMaxWidth == androidx.compose.ui.unit.Dp.Unspecified) dimens.contentMaxWidth else dimens.contentMaxWidth + dimens.pagePadding * 2)
                .fillMaxWidth()
                .then(if (scrollable) Modifier.verticalScroll(scrollState) else Modifier)
                .padding(horizontal = dimens.pagePadding, vertical = dimens.pagePadding),
            verticalArrangement = Arrangement.spacedBy(dimens.sectionGap),
            content = content,
        )
    }
}

/**
 * 제목 줄과 스크롤되는 본문을 가진 기본 화면 틀. [onBack]이 있으면 뒤로가기 버튼을 보인다.
 * 내비게이션 틀 없이 단독으로 뜨는 화면(로그인, 설정 등)에 쓴다.
 */
@Composable
fun AppScaffold(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = AppTheme.colors
    Column(modifier.fillMaxSize().background(colors.background).safeDrawingPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = AppTheme.dimens.pagePadding - 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (onBack != null) {
                Box(
                    Modifier.size(40.dp).clip(androidx.compose.foundation.shape.CircleShape).clickable(role = Role.Button, onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) {
                    AppIcon(AppIcons.ChevronRight, Modifier.rotate(180f), tint = colors.textPrimary, contentDescription = stringResource(R.string.action_back))
                }
            }
            Text(title, style = AppTheme.typography.title, color = colors.textPrimary)
        }
        AppPage(Modifier.weight(1f), content = content)
    }
}
