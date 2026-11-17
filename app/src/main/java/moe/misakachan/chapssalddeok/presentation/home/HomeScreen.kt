package moe.misakachan.chapssalddeok.presentation.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
    val onNavigate: (AppNavDestination) -> Unit = {},
)

@Composable
fun HomeRoute(actions: HomeActions = HomeActions(), viewModel: HomeViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(state, actions)
}

/** 화면 종류에 맞는 홈을 고른다. 태블릿·폰은 파일이 따로이고 같은 [HomeUiState]와 [HomeActions]를 받는다. */
@Composable
fun HomeScreen(state: HomeUiState, actions: HomeActions = HomeActions()) {
    when (AppTheme.formFactor) {
        AppFormFactor.Tablet -> HomeTabletScreen(state, actions)
        AppFormFactor.Phone -> HomePhoneScreen(state, actions)
    }
}
