package moe.misakachan.chapssalddeok.presentation.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.Text
import moe.misakachan.chapssalddeok.ui.component.*
import moe.misakachan.chapssalddeok.ui.theme.AppTheme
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

/** Figma 218:5673: full-width practice list, with sorting and date filters. */
@Composable
fun HistoryTabletScreen(state: HistoryUiState, actions: HistoryActions) {
    var oldestFirst by rememberSaveable { mutableStateOf(false) }
    var filters by rememberSaveable { mutableStateOf(state.filtersExpanded) }
    var media by rememberSaveable { mutableStateOf("전체") }
    var days by rememberSaveable { mutableStateOf(0) }
    val entries = state.entries.filter { entry ->
        (media == "전체" || entry.media == media) && (days == 0 || runCatching {
            java.time.LocalDate.parse(entry.date).isAfter(java.time.LocalDate.now().minusDays(days.toLong()))
        }.getOrDefault(false))
    }.sortedByDescending { it.date }.let { if (oldestFirst) it.reversed() else it }
    TabletNavigationShell(
        selected = AppNavDestination.History,
        onSelect = actions.onNavigate,
        sidebarFooter = { StandardSidebarFooter(state.userName) },
    ) {
        AppPage {
            AppPageHeader(title = "쌓인 연습만큼, 달라지는 나의 답변", eyebrow = "MY INTERVIEW HISTORY",
                subtitle = "지난 연습을 돌아보고, 다음 면접의 자신감을 만들어보세요.")
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("총 ${entries.size}개의 연습", Modifier.weight(1f), color = AppTheme.colors.textSecondary)
                AppButton(if (oldestFirst) "오래된순" else "최신순", { oldestFirst = !oldestFirst },
                    variant = AppButtonVariant.Text, fullWidth = false, textColor = AppTheme.colors.textSecondary)
                AppButton("필터", { filters = !filters }, variant = AppButtonVariant.Text, fullWidth = false,
                    textColor = AppTheme.colors.textSecondary)
            }
            if (filters) AppCard {
                AppSegmentedTabs(listOf("전체", HistoryEntry.MEDIA_MOCK, HistoryEntry.MEDIA_PHONE).map { AppTabOption(it, it) }, media, { media = it })
                AppSegmentedTabs(listOf(AppTabOption(0, "전체"), AppTabOption(7, "최근 7일"), AppTabOption(30, "최근 30일")),
                    days, { days = it })
            }
            HistoryLoadStatus(state, actions.onRetry)
            if (entries.isEmpty() && !state.loading && state.error == null) AppCard {
                Column(Modifier.fillMaxWidth().height(560.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)) {
                    AppIcon(AppIcons.NavHistory, tint = AppTheme.colors.primary, size = 64.dp)
                    Text("아직 첫 번째 연습을 기다리고 있어요", style = AppTheme.typography.title, color = AppTheme.colors.textPrimary)
                    Text("모의면접을 마치면 이곳에 기록과 피드백이 쌓여요.", style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
                    AppButton("첫 모의면접 시작하기", { actions.onNavigate(AppNavDestination.Interview) }, fullWidth = false)
                }
            }
            if (entries.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    entries.forEach { entry ->
                        AppCard(Modifier.fillMaxWidth(), onClick = { actions.onOpen(entry) }) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(32.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.width(128.dp)) {
                                    Text(entry.date.replace("-", "."), style = AppTheme.typography.body, color = AppTheme.colors.textPrimary)
                                    Text(entry.time, style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
                                }
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("${entry.jobRole} 모의면접", style = AppTheme.typography.bodyStrong, color = AppTheme.colors.textPrimary)
                                    Text(listOfNotNull(entry.media, entry.duration).joinToString(" · "), style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
                                }
                                Text("›", color = AppTheme.colors.textSecondary)
                            }
                        }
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
