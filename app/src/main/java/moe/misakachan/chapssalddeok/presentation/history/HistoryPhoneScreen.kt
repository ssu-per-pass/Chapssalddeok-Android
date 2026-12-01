package moe.misakachan.chapssalddeok.presentation.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import moe.misakachan.chapssalddeok.ui.component.AppButton
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import moe.misakachan.chapssalddeok.ui.component.AppCard
import moe.misakachan.chapssalddeok.ui.component.AppCardHeader
import moe.misakachan.chapssalddeok.ui.component.AppPage
import moe.misakachan.chapssalddeok.ui.component.AppPageHeader
import moe.misakachan.chapssalddeok.ui.component.AppScoreBars
import moe.misakachan.chapssalddeok.ui.component.EmptyState
import moe.misakachan.chapssalddeok.ui.component.layout.AppNavDestination
import moe.misakachan.chapssalddeok.ui.component.layout.PhoneNavigationShell
import moe.misakachan.chapssalddeok.ui.preview.PreviewPhone
import moe.misakachan.chapssalddeok.ui.preview.PhonePreviewFrame
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

/** 폰 면접 기록: 점수 추이 그래프 아래에 기록 목록을 세로로 쌓는다. */
@Composable
fun HistoryPhoneScreen(state: HistoryUiState, actions: HistoryActions) {
    PhoneNavigationShell(selected = AppNavDestination.History, onSelect = actions.onNavigate) {
        AppPage {
            var showChart by rememberSaveable { mutableStateOf(false) }
            AppPageHeader(title = "면접 기록", trailing = if (state.entries.isNotEmpty()) {
                { HistoryChartButton(showChart = showChart, onClick = { showChart = !showChart }) }
            } else null)
            if (state.entries.isEmpty() && (state.loading || state.error != null)) {
                HistoryLoadStatus(state, actions.onRetry)
            } else if (state.entries.isEmpty()) {
                AppCard {
                    EmptyState("아직 면접 기록이 없어요.")
                    AppButton("첫 면접 시작", { actions.onNavigate(AppNavDestination.Interview) })
                }
            } else {
                HistoryLoadStatus(state, actions.onRetry)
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

@Composable
private fun HistoryChartButton(showChart: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        Modifier
            .clip(shape)
            .background(AppTheme.colors.surface)
            .border(0.8.dp, AppTheme.colors.borderStrong, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 5.dp),
    ) {
        Text(
            if (showChart) "점수 추이 접기" else "점수 추이 보기",
            style = AppTheme.typography.caption.copy(fontWeight = FontWeight.Medium, lineHeight = 16.8.sp),
            color = AppTheme.colors.textPrimary,
        )
    }
}

@PreviewPhone
@Composable
private fun HistoryPhonePreview() {
    ChapssalddeokTheme(AppFormFactor.Phone) { PhonePreviewFrame { HistoryPhoneScreen(sampleHistoryState, HistoryActions()) } }
}

@PreviewPhone
@Composable
private fun HistoryPhoneEmptyPreview() {
    ChapssalddeokTheme(AppFormFactor.Phone) { PhonePreviewFrame { HistoryPhoneScreen(emptyHistoryState, HistoryActions()) } }
}
