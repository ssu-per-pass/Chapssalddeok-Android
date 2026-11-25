package moe.misakachan.chapssalddeok.presentation.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.component.AppBadge
import moe.misakachan.chapssalddeok.ui.component.AppBadgeShape
import moe.misakachan.chapssalddeok.ui.component.AppCard
import moe.misakachan.chapssalddeok.ui.component.AppIllustration
import moe.misakachan.chapssalddeok.ui.component.AppScoreBar
import moe.misakachan.chapssalddeok.ui.component.AppTone
import moe.misakachan.chapssalddeok.ui.component.VerdictArt
import moe.misakachan.chapssalddeok.ui.component.layout.AppNavDestination
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

/** `GET /interviews` 한 줄. 리포트가 없으면 [overallScore]와 [pass]가 null이다. */
data class HistoryEntry(val sessionId: String, val date: String, val jobRole: String, val overallScore: Int?, val pass: Boolean?, val media: String = "영상 면접", val time: String = "오후 7:20", val duration: String = "10분 24초", val questionCount: Int? = null)

data class HistoryUiState(val entries: List<HistoryEntry> = emptyList(), val userName: String = "", val filtersExpanded: Boolean = false)

data class HistoryActions(
    val onOpen: (HistoryEntry) -> Unit = {},
    val onNavigate: (AppNavDestination) -> Unit = {},
)

/** 화면 종류에 맞는 면접 기록 화면을 고른다. 태블릿·폰은 파일이 따로이고 같은 상태와 동작을 받는다. */
@Composable
fun HistoryScreen(state: HistoryUiState, actions: HistoryActions = HistoryActions()) {
    when (AppTheme.formFactor) {
        AppFormFactor.Tablet -> HistoryTabletScreen(state, actions)
        AppFormFactor.Phone -> HistoryPhoneScreen(state, actions)
    }
}

/** 그래프용 막대 목록(오래된 것부터, 최대 8개). */
internal fun HistoryUiState.scoreBars(): List<AppScoreBar> =
    entries.take(8).reversed().map { AppScoreBar(it.date.takeLast(5), it.overallScore, it.pass) }

/** 기록 한 줄 카드(두 화면 공통): 판정 그림, 날짜·직무, 점수 배지. */
@Composable
internal fun HistoryEntryCard(entry: HistoryEntry, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    AppCard(modifier, onClick = onOpen, padding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            when (entry.pass) {
                true -> AppIllustration(VerdictArt.PassSmile.image, Modifier.size(52.dp))
                false -> AppIllustration(VerdictArt.Fail.image, Modifier.size(52.dp))
                null -> Unit
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(entry.date, style = AppTheme.typography.bodyStrong, color = AppTheme.colors.textPrimary)
                Text(entry.jobRole, style = AppTheme.typography.bodySmall, color = AppTheme.colors.textPrimary)
                Text(listOfNotNull(entry.time, entry.media, entry.questionCount?.let { "${it}문항" }).joinToString(" · "),
                    style = AppTheme.typography.bodySmall, color = AppTheme.colors.textSecondary)
            }
            when (entry.pass) {
                true -> AppBadge("찹쌀떡 · ${entry.overallScore}점", tone = AppTone.Primary, shape = AppBadgeShape.Pill)
                false -> AppBadge("미역국 · ${entry.overallScore}점", tone = AppTone.Error, shape = AppBadgeShape.Pill)
                null -> AppBadge("리포트 없음", tone = AppTone.Neutral, shape = AppBadgeShape.Pill)
            }
        }
    }
}

internal val sampleHistoryState = HistoryUiState(
    listOf(
        HistoryEntry("1", "2026-10-25", "안드로이드 개발", 77, true),
        HistoryEntry("2", "2026-10-24", "안드로이드 개발", 52, false),
        HistoryEntry("3", "2026-10-20", "백엔드 개발", 64, true),
        HistoryEntry("4", "2026-10-12", "안드로이드 개발", null, null),
    ),
    userName = "건우",
)

internal val emptyHistoryState = HistoryUiState(userName = "건우")
