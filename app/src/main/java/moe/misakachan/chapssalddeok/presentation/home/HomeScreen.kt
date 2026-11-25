package moe.misakachan.chapssalddeok.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import moe.misakachan.chapssalddeok.ui.component.AppButton
import moe.misakachan.chapssalddeok.ui.component.AppButtonSize
import moe.misakachan.chapssalddeok.ui.component.AppButtonVariant
import moe.misakachan.chapssalddeok.ui.component.AppInfoBanner
import moe.misakachan.chapssalddeok.ui.component.AppLoadingIndicator
import moe.misakachan.chapssalddeok.ui.component.AppTone
import moe.misakachan.chapssalddeok.ui.component.layout.AppNavDestination
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme
import org.koin.androidx.compose.koinViewModel

/** 홈에서 이동할 수 있는 곳. 네비게이션 구성은 [moe.misakachan.chapssalddeok.presentation.navigation]이 맡는다. */
data class HomeActions(
    val onStartInterview: () -> Unit = {},
    val onManageResume: () -> Unit = {},
    val onOpenReport: () -> Unit = {},
    val onCheckSchedule: () -> Unit = {},
    val onRetry: () -> Unit = {},
    val onNavigate: (AppNavDestination) -> Unit = {},
)

/**
 * 홈 화면과 [HomeViewModel]을 잇는다. 화면이 다시 보일 때마다 새로 불러오고,
 * [onOpenReport]에는 지난 연습의 면접 id를 넘긴다.
 */
@Composable
fun HomeRoute(
    actions: HomeActions = HomeActions(),
    onOpenReport: (sessionId: String) -> Unit = {},
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }
    HomeScreen(
        state,
        actions.copy(
            onOpenReport = { state.practice?.sessionId?.takeIf { it.isNotEmpty() }?.let(onOpenReport) },
            onRetry = viewModel::refresh,
        ),
    )
}

/** 화면 종류에 맞는 홈을 고른다. 태블릿·폰은 파일이 따로이고 같은 [HomeUiState]와 [HomeActions]를 받는다. */
@Composable
fun HomeScreen(state: HomeUiState, actions: HomeActions = HomeActions()) {
    when (AppTheme.formFactor) {
        AppFormFactor.Tablet -> HomeTabletScreen(state, actions)
        AppFormFactor.Phone -> HomePhoneScreen(state, actions)
    }
}

/** 불러오는 중이면 진행 표시, 실패했으면 이유와 '다시 시도'를 보여 준다. 둘 다 아니면 아무것도 그리지 않는다. */
@Composable
internal fun HomeLoadStatus(state: HomeUiState, onRetry: () -> Unit) {
    if (state.error != null) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.Start) {
            AppInfoBanner(state.error, tone = AppTone.Error)
            AppButton("다시 시도", onRetry, variant = AppButtonVariant.Text, size = AppButtonSize.Small, fullWidth = false)
        }
    } else if (state.loading) {
        AppLoadingIndicator()
    }
}
