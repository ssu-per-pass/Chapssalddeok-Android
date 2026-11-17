package moe.misakachan.chapssalddeok.presentation.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import moe.misakachan.chapssalddeok.ui.component.AppButton
import moe.misakachan.chapssalddeok.ui.component.AppScaffold
import moe.misakachan.chapssalddeok.ui.component.AppSecondaryButton
import moe.misakachan.chapssalddeok.ui.component.ChapssalddeokText
import moe.misakachan.chapssalddeok.ui.preview.TabletPhonePreview
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme
import org.koin.androidx.compose.koinViewModel

/** 홈에서 이동할 수 있는 곳. 네비게이션 구성은 [moe.misakachan.chapssalddeok.presentation.navigation]이 맡는다. */
data class HomeActions(
    val onStartInterview: () -> Unit = {},
    val onResumes: () -> Unit = {},
    val onHistory: () -> Unit = {},
    val onPhoneSchedule: () -> Unit = {},
)

@Composable
fun HomeRoute(actions: HomeActions = HomeActions(), viewModel: HomeViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(state, actions)
}

@Composable
fun HomeScreen(state: HomeUiState, actions: HomeActions = HomeActions()) {
    AppScaffold(title = "찹쌀떡") {
        ChapssalddeokText(text = state.welcomeMessage, modifier = Modifier)
        AppButton("모의 면접 시작", actions.onStartInterview)
        AppSecondaryButton("전화 면접 예약", actions.onPhoneSchedule)
        AppSecondaryButton("내 이력서", actions.onResumes)
        AppSecondaryButton("면접 기록", actions.onHistory)
    }
}

@TabletPhonePreview
@Composable
private fun HomeScreenPreview() {
    ChapssalddeokTheme { HomeScreen(HomeUiState("찹쌀떡에 오신 것을 환영합니다")) }
}
