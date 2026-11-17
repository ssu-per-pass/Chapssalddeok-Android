package moe.misakachan.chapssalddeok.presentation.report

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.component.AppBadge
import moe.misakachan.chapssalddeok.ui.component.AppCard
import moe.misakachan.chapssalddeok.ui.component.AppCardHeader
import moe.misakachan.chapssalddeok.ui.component.AppCardStyle
import moe.misakachan.chapssalddeok.ui.component.AppFeedbackCard
import moe.misakachan.chapssalddeok.ui.component.AppInfoBanner
import moe.misakachan.chapssalddeok.ui.component.AppMetricCard
import moe.misakachan.chapssalddeok.ui.component.AppPage
import moe.misakachan.chapssalddeok.ui.component.AppPageHeader
import moe.misakachan.chapssalddeok.ui.component.AppQuestionRow
import moe.misakachan.chapssalddeok.ui.component.AppQuoteBox
import moe.misakachan.chapssalddeok.ui.component.AppTone
import moe.misakachan.chapssalddeok.ui.component.MetricRow
import moe.misakachan.chapssalddeok.ui.component.VerdictBadge
import moe.misakachan.chapssalddeok.ui.component.layout.AppNavDestination
import moe.misakachan.chapssalddeok.ui.component.layout.StandardSidebarFooter
import moe.misakachan.chapssalddeok.ui.component.layout.TabletNavigationShell
import moe.misakachan.chapssalddeok.ui.preview.PreviewTablet
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

/** 태블릿·폴더블 리포트: 판정 요약, 지표 한 줄, 질문별 피드백(왼쪽)과 선택한 질문 상세(오른쪽). 디자인 `A-F01`·`A-F02`를 따른다. */
@Composable
fun ReportTabletScreen(state: ReportUiState, actions: ReportActions) {
    var selected by remember { mutableIntStateOf(state.questions.indexOfFirst { it.answerQuote != null }.coerceAtLeast(0)) }
    TabletNavigationShell(
        selected = AppNavDestination.History,
        onSelect = actions.onNavigate,
        sidebarFooter = { StandardSidebarFooter(state.userName) },
    ) {
        AppPage {
            AppPageHeader(
                title = "한 번의 연습이, 다음 답변을 바꿔요",
                eyebrow = "INTERVIEW REPORT",
                subtitle = state.meta.ifBlank { null },
            )
            AppCard(style = AppCardStyle.Highlight, spacing = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    VerdictBadge(state.pass)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("오늘의 피드백", style = AppTheme.typography.caption, color = AppTheme.colors.primary)
                        Text(state.summary, style = AppTheme.typography.title, color = AppTheme.colors.textPrimary)
                        if (!state.contentEvaluated) {
                            Text("내용 평가 없이 말하기·태도 점수만으로 만든 리포트예요.", style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("종합", style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
                        Text("${state.overallScore}점", style = AppTheme.typography.headline, color = AppTheme.colors.primary)
                    }
                }
            }
            if (state.speechMetrics.isNotEmpty()) {
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    state.speechMetrics.forEach { (label, value) -> AppMetricCard(label, value, Modifier.weight(1f).fillMaxHeight()) }
                }
            }
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                AppCard(Modifier.weight(1f).fillMaxHeight(), spacing = 4.dp) {
                    AppCardHeader("질문별 피드백")
                    state.questions.forEachIndexed { index, q ->
                        AppQuestionRow(q.number, q.title, q.badge, badgeTone = q.badgeTone, selected = index == selected, onClick = { selected = index })
                    }
                    if (state.questions.isEmpty()) Text("질문별 결과가 아직 없어요.", style = AppTheme.typography.body, color = AppTheme.colors.textSecondary)
                }
                val detail = state.questions.getOrNull(selected)
                AppCard(Modifier.weight(1.7f).fillMaxHeight(), spacing = 16.dp) {
                    AppCardHeader(detail?.let { "Q%02d. ${it.title}".format(it.number) } ?: "이번 면접 한눈에 보기")
                    detail?.answerQuote?.let { AppQuoteBox(it, label = "내 답변") }
                    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        val strengths = detail?.strength?.let { listOf(it) } ?: state.strengths
                        val improvements = detail?.improvement?.let { listOf(it) } ?: state.improvements
                        AppFeedbackCard("잘한 점", strengths.joinToString("\n"), Modifier.weight(1f).fillMaxHeight(), tone = AppTone.Success)
                        AppFeedbackCard("보완할 점", improvements.joinToString("\n"), Modifier.weight(1f).fillMaxHeight(), tone = AppTone.Warning)
                    }
                    if (state.ncsScores.isNotEmpty()) {
                        Text("NCS 직업기초능력", style = AppTheme.typography.label, color = AppTheme.colors.textPrimary)
                        state.ncsScores.forEach { (label, score) -> MetricRow(label, "${score}점") }
                    }
                }
            }
            state.nextGoal?.let {
                AppCard(spacing = 6.dp) {
                    Text("다음 연습의 목표", style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
                    Text(it, style = AppTheme.typography.subtitle, color = AppTheme.colors.primary)
                }
            }
        }
    }
}

@PreviewTablet
@Composable
private fun ReportTabletPreview() {
    ChapssalddeokTheme(AppFormFactor.Tablet) { ReportTabletScreen(sampleReportState, ReportActions()) }
}

@PreviewTablet
@Composable
private fun ReportTabletFailPreview() {
    ChapssalddeokTheme(AppFormFactor.Tablet) { ReportTabletScreen(failReportState, ReportActions()) }
}
