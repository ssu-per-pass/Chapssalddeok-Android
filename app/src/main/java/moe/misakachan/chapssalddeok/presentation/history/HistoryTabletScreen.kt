package moe.misakachan.chapssalddeok.presentation.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.component.AppCard
import moe.misakachan.chapssalddeok.ui.component.AppCardHeader
import moe.misakachan.chapssalddeok.ui.component.AppPage
import moe.misakachan.chapssalddeok.ui.component.AppPageHeader
import moe.misakachan.chapssalddeok.ui.component.AppScoreBars
import moe.misakachan.chapssalddeok.ui.component.EmptyState
import moe.misakachan.chapssalddeok.ui.component.layout.AppNavDestination
import moe.misakachan.chapssalddeok.ui.component.layout.StandardSidebarFooter
import moe.misakachan.chapssalddeok.ui.component.layout.TabletNavigationShell
import moe.misakachan.chapssalddeok.ui.preview.PreviewTablet
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

/** 태블릿·폴더블 면접 기록: 왼쪽 점수 추이 그래프, 오른쪽 기록 목록. 디자인 시안이 없어서 공통 컴포넌트로 구성한 임시 화면이다. */
@Composable
fun HistoryTabletScreen(state: HistoryUiState, actions: HistoryActions) {
    TabletNavigationShell(
        selected = AppNavDestination.History,
        onSelect = actions.onNavigate,
        sidebarFooter = { StandardSidebarFooter(state.userName) },
    ) {
        AppPage {
            AppPageHeader(title = "면접 기록", eyebrow = "HISTORY", subtitle = "연습할수록 점수가 어떻게 달라지는지 살펴보세요.")
            if (state.entries.isEmpty()) {
                AppCard { EmptyState("아직 면접 기록이 없어요.\n첫 모의면접을 시작해보세요.") }
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.Top) {
                    AppCard(Modifier.weight(1f), spacing = 16.dp) {
                        AppCardHeader("점수 추이")
                        AppScoreBars(state.scoreBars())
                    }
                    Column(Modifier.weight(1.4f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        state.entries.forEach { HistoryEntryCard(it, onOpen = { actions.onOpen(it) }) }
                    }
                }
            }
        }
    }
}

@PreviewTablet
@Composable
private fun HistoryTabletPreview() {
    ChapssalddeokTheme(AppFormFactor.Tablet) { HistoryTabletScreen(sampleHistoryState, HistoryActions()) }
}

@PreviewTablet
@Composable
private fun HistoryTabletEmptyPreview() {
    ChapssalddeokTheme(AppFormFactor.Tablet) { HistoryTabletScreen(emptyHistoryState, HistoryActions()) }
}
