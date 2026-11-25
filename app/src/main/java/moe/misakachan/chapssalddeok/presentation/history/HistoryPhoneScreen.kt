package moe.misakachan.chapssalddeok.presentation.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import moe.misakachan.chapssalddeok.ui.component.AppButton
import moe.misakachan.chapssalddeok.ui.component.AppButtonVariant
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.component.AppCard
import moe.misakachan.chapssalddeok.ui.component.AppCardHeader
import moe.misakachan.chapssalddeok.ui.component.AppPage
import moe.misakachan.chapssalddeok.ui.component.AppPageHeader
import moe.misakachan.chapssalddeok.ui.component.AppScoreBars
import moe.misakachan.chapssalddeok.ui.component.EmptyState
import moe.misakachan.chapssalddeok.ui.component.layout.AppNavDestination
import moe.misakachan.chapssalddeok.ui.component.layout.PhoneNavigationShell
import moe.misakachan.chapssalddeok.ui.preview.PreviewPhone
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

/** 폰 면접 기록: 점수 추이 그래프 아래에 기록 목록을 세로로 쌓는다. 시안이 없어서 공통 컴포넌트로 구성한 임시 화면이다. */
@Composable
fun HistoryPhoneScreen(state: HistoryUiState, actions: HistoryActions) {
    PhoneNavigationShell(selected = AppNavDestination.History, onSelect = actions.onNavigate) {
        AppPage {
            var showChart by rememberSaveable { mutableStateOf(false) }
            AppPageHeader(title = "면접 기록")
            if (state.entries.isEmpty() && (state.loading || state.error != null)) {
                HistoryLoadStatus(state, actions.onRetry)
            } else if (state.entries.isEmpty()) {
                AppCard {
                    EmptyState("아직 면접 기록이 없어요.")
                    AppButton("첫 면접 시작", { actions.onNavigate(AppNavDestination.Interview) })
                }
            } else {
                HistoryLoadStatus(state, actions.onRetry)
                AppButton(if (showChart) "점수 추이 접기" else "점수 추이 보기", { showChart = !showChart }, variant = AppButtonVariant.Secondary)
                if (showChart) AppCard(spacing = 16.dp) {
                    AppCardHeader("점수 추이")
                    AppScoreBars(state.scoreBars(), chartHeight = 96.dp)
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    state.entries.forEach { HistoryEntryCard(it, onOpen = { actions.onOpen(it) }) }
                }
            }
        }
    }
}

@PreviewPhone
@Composable
private fun HistoryPhonePreview() {
    ChapssalddeokTheme(AppFormFactor.Phone) { HistoryPhoneScreen(sampleHistoryState, HistoryActions()) }
}

@PreviewPhone
@Composable
private fun HistoryPhoneEmptyPreview() {
    ChapssalddeokTheme(AppFormFactor.Phone) { HistoryPhoneScreen(emptyHistoryState, HistoryActions()) }
}
