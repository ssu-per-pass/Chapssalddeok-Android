package moe.misakachan.chapssalddeok.presentation.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import moe.misakachan.chapssalddeok.ui.component.AppButton
import moe.misakachan.chapssalddeok.ui.component.AppButtonSize
import moe.misakachan.chapssalddeok.ui.component.AppButtonVariant
import moe.misakachan.chapssalddeok.ui.component.AppInfoBanner
import moe.misakachan.chapssalddeok.ui.component.AppLoadingIndicator
import org.koin.androidx.compose.koinViewModel
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import moe.misakachan.chapssalddeok.ui.component.AppBadge
import moe.misakachan.chapssalddeok.ui.component.AppBadgeShape
import moe.misakachan.chapssalddeok.ui.component.AppCard
import moe.misakachan.chapssalddeok.ui.component.AppIllustration
import moe.misakachan.chapssalddeok.ui.component.AppScoreBar
import moe.misakachan.chapssalddeok.ui.component.AppTone
import moe.misakachan.chapssalddeok.ui.component.MascotFace
import moe.misakachan.chapssalddeok.ui.component.layout.AppNavDestination
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

/**
 * `GET /interviews` 한 줄. 리포트가 없으면 [overallScore]와 [pass]가 null이다.
 * [media]는 면접 방식(모의면접·전화면접)이고, 서버가 모르는 값인 [duration]·[questionCount]는 null이면 숨긴다.
 * [finished]가 false면 아직 끝나지 않은 면접이라 리포트를 열 수 없다.
 */
data class HistoryEntry(val sessionId: String, val date: String, val jobRole: String, val overallScore: Int?, val pass: Boolean?, val media: String = MEDIA_MOCK, val time: String = "오후 7:20", val duration: String? = null, val questionCount: Int? = null, val finished: Boolean = true) {
    companion object {
        const val MEDIA_MOCK = "모의면접"
        const val MEDIA_PHONE = "전화면접"
    }
}

/** [loading]은 불러오는 중, [error]는 마지막 불러오기에서 실패한 이유(한국어)다. */
data class HistoryUiState(val entries: List<HistoryEntry> = emptyList(), val userName: String = "", val filtersExpanded: Boolean = false, val loading: Boolean = false, val error: String? = null)

data class HistoryActions(
    val onOpen: (HistoryEntry) -> Unit = {},
    val onNavigate: (AppNavDestination) -> Unit = {},
    val onRetry: () -> Unit = {},
)

/** 면접 기록 화면과 [HistoryViewModel]을 잇는다. 화면이 다시 보일 때마다 새로 불러오고, 끝난 면접만 리포트로 연다. */
@Composable
fun HistoryRoute(
    userName: String = "",
    actions: HistoryActions = HistoryActions(),
    onOpenReport: (sessionId: String) -> Unit = {},
    viewModel: HistoryViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }
    HistoryScreen(
        if (userName.isNotBlank()) state.copy(userName = userName) else state,
        actions.copy(onOpen = { if (it.finished) onOpenReport(it.sessionId) }, onRetry = viewModel::refresh),
    )
}

/** 불러오는 중이면 진행 표시, 실패했으면 이유와 '다시 시도'를 보여 준다. 둘 다 아니면 아무것도 그리지 않는다. */
@Composable
internal fun HistoryLoadStatus(state: HistoryUiState, onRetry: () -> Unit) {
    if (state.error != null) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.Start) {
            AppInfoBanner(state.error, tone = AppTone.Error)
            AppButton("다시 시도", onRetry, variant = AppButtonVariant.Text, size = AppButtonSize.Small, fullWidth = false)
        }
    } else if (state.loading) {
        AppLoadingIndicator()
    }
}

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

/** 폰 기록 한 줄 카드: 판정 그림, 날짜·직무, 점수 배지. */
@Composable
internal fun HistoryEntryCard(entry: HistoryEntry, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    AppCard(modifier, onClick = onOpen, padding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            when (entry.pass) {
                true -> AppIllustration(MascotFace.SmallYum.image, Modifier.size(52.dp))
                false -> AppIllustration(MascotFace.SmallCry.image, Modifier.size(52.dp))
                null -> if (entry.finished) AppIllustration(MascotFace.Worried.image, Modifier.size(52.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(entry.date, style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
                Text(entry.jobRole, style = AppTheme.typography.bodyStrong.copy(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold), color = AppTheme.colors.textPrimary)
                Text(listOfNotNull(entry.time, entry.media, entry.questionCount?.let { "${it}문항" }).joinToString(" · "),
                    style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
            }
            when (entry.pass) {
                true -> AppBadge("찹쌀떡 · ${entry.overallScore}점", tone = AppTone.Primary, shape = AppBadgeShape.Pill)
                false -> AppBadge("미역국 · ${entry.overallScore}점", tone = AppTone.Error, shape = AppBadgeShape.Pill)
                null -> AppBadge(if (entry.finished) "리포트 없음" else "미완료", tone = AppTone.Neutral, shape = AppBadgeShape.Pill)
            }
        }
    }
}

// 프리뷰·디버그(FigmaStates) 전용 예시 데이터. 운영 경로에서는 쓰지 않는다.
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
