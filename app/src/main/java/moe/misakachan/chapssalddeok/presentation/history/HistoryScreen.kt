package moe.misakachan.chapssalddeok.presentation.history

import androidx.compose.runtime.Composable
import moe.misakachan.chapssalddeok.ui.component.AppCard
import moe.misakachan.chapssalddeok.ui.component.AppScaffold
import moe.misakachan.chapssalddeok.ui.component.BodyText
import moe.misakachan.chapssalddeok.ui.component.EmptyState
import moe.misakachan.chapssalddeok.ui.component.SectionTitle
import moe.misakachan.chapssalddeok.ui.preview.TabletPhonePreview
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

/** `GET /interviews` 한 줄. 리포트가 없으면 [overallScore]와 [pass]가 null이다. */
data class HistoryEntry(val sessionId: String, val date: String, val jobRole: String, val overallScore: Int?, val pass: Boolean?)

@Composable
fun HistoryScreen(entries: List<HistoryEntry>, onBack: () -> Unit, onOpen: (HistoryEntry) -> Unit) {
    AppScaffold(title = "면접 기록", onBack = onBack) {
        if (entries.isEmpty()) EmptyState("아직 면접 기록이 없습니다.")
        // 점수 추이 그래프 자리. 와이어프레임에서는 점수 열만 보여주고, 그래프는 디자인 확정 후 추가한다.
        if (entries.any { it.overallScore != null }) SectionTitle("점수 추이")
        entries.forEach { entry ->
            AppCard(onClick = { onOpen(entry) }) {
                BodyText("${entry.date} · ${entry.jobRole}")
                BodyText(
                    when (entry.pass) {
                        true -> "찹쌀떡 · ${entry.overallScore}점"
                        false -> "미역국 · ${entry.overallScore}점"
                        null -> "리포트 없음"
                    },
                )
            }
        }
    }
}

@TabletPhonePreview
@Composable
private fun HistoryScreenPreview() {
    ChapssalddeokTheme {
        HistoryScreen(
            listOf(
                HistoryEntry("1", "2026-11-10", "백엔드 개발자", 77, true),
                HistoryEntry("2", "2026-11-08", "백엔드 개발자", 52, false),
                HistoryEntry("3", "2026-11-05", "백엔드 개발자", null, null),
            ),
            onBack = {}, onOpen = {},
        )
    }
}
