package moe.misakachan.chapssalddeok.presentation.report

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.component.AppCard
import moe.misakachan.chapssalddeok.ui.component.AppCardHeader
import moe.misakachan.chapssalddeok.ui.component.AppCardStyle
import moe.misakachan.chapssalddeok.ui.component.AppFeedbackCard
import moe.misakachan.chapssalddeok.ui.component.AppMetricCard
import moe.misakachan.chapssalddeok.ui.component.AppPage
import moe.misakachan.chapssalddeok.ui.component.AppPageHeader
import moe.misakachan.chapssalddeok.ui.component.AppQuestionRow
import moe.misakachan.chapssalddeok.ui.component.AppQuoteBox
import moe.misakachan.chapssalddeok.ui.component.AppTone
import moe.misakachan.chapssalddeok.ui.component.MetricRow
import moe.misakachan.chapssalddeok.ui.component.VerdictBadge
import moe.misakachan.chapssalddeok.ui.component.layout.AppNavDestination
import moe.misakachan.chapssalddeok.ui.component.layout.PhoneNavigationShell
import moe.misakachan.chapssalddeok.ui.preview.PreviewPhone
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

/**
 * 폰 리포트: 판정 요약, 지표(2열), 질문별 피드백 목록과 선택한 질문 상세를 세로로 쌓는다.
 * 폰용 시안이 아직 없어서 태블릿 시안을 1열로 재배치한 임시 구성이다.
 */
@Composable
fun ReportPhoneScreen(state: ReportUiState, actions: ReportActions) {
    var selected by remember { mutableIntStateOf(state.questions.indexOfFirst { it.answerQuote != null }.coerceAtLeast(0)) }
    PhoneNavigationShell(selected = AppNavDestination.History, onSelect = actions.onNavigate) {
        AppPage {
            AppPageHeader(
                title = "한 번의 연습이,\n다음 답변을 바꿔요",
                eyebrow = "INTERVIEW REPORT",
                subtitle = state.meta.ifBlank { null },
            )
            AppCard(style = AppCardStyle.Highlight, spacing = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    VerdictBadge(state.pass)
                    Column(horizontalAlignment = Alignment.End) {
                        Text("종합", style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
                        Text("${state.overallScore}점", style = AppTheme.typography.headline, color = AppTheme.colors.primary)
                    }
                }
                Text("오늘의 피드백", style = AppTheme.typography.caption, color = AppTheme.colors.primary)
                Text(state.summary, style = AppTheme.typography.subtitle, color = AppTheme.colors.textPrimary)
                if (!state.contentEvaluated) {
                    Text("내용 평가 없이 말하기·태도 점수만으로 만든 리포트예요.", style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
                }
            }
            // 폰은 지표를 2열로 배치한다
            state.speechMetrics.chunked(2).forEach { pair ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { (label, value) -> AppMetricCard(label, value, Modifier.weight(1f)) }
                    if (pair.size == 1) Column(Modifier.weight(1f)) {}
                }
            }
            AppCard(spacing = 4.dp) {
                AppCardHeader("질문별 피드백")
                state.questions.forEachIndexed { index, q ->
                    AppQuestionRow(q.number, q.title, q.badge, badgeTone = q.badgeTone, selected = index == selected, onClick = { selected = index })
                }
            }
            val detail = state.questions.getOrNull(selected)
            AppCard(spacing = 14.dp) {
                AppCardHeader(detail?.let { "Q%02d. ${it.title}".format(it.number) } ?: "이번 면접 한눈에 보기")
                detail?.answerQuote?.let { AppQuoteBox(it, label = "내 답변") }
                val strengths = detail?.strength?.let { listOf(it) } ?: state.strengths
                val improvements = detail?.improvement?.let { listOf(it) } ?: state.improvements
                AppFeedbackCard("잘한 점", strengths.joinToString("\n"), Modifier.fillMaxWidth(), tone = AppTone.Success)
                AppFeedbackCard("보완할 점", improvements.joinToString("\n"), Modifier.fillMaxWidth(), tone = AppTone.Warning)
                if (state.ncsScores.isNotEmpty()) {
                    Text("NCS 직업기초능력", style = AppTheme.typography.label, color = AppTheme.colors.textPrimary)
                    state.ncsScores.forEach { (label, score) -> MetricRow(label, "${score}점") }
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

@PreviewPhone
@Composable
private fun ReportPhonePreview() {
    ChapssalddeokTheme(AppFormFactor.Phone) { ReportPhoneScreen(sampleReportState, ReportActions()) }
}

@PreviewPhone
@Composable
private fun ReportPhoneFailPreview() {
    ChapssalddeokTheme(AppFormFactor.Phone) { ReportPhoneScreen(failReportState, ReportActions()) }
}
