package moe.misakachan.chapssalddeok.presentation.report

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.component.*
import moe.misakachan.chapssalddeok.ui.component.layout.*
import moe.misakachan.chapssalddeok.ui.theme.*

enum class ReportPhase { Loading, Summary, Detail }

private const val NO_ANSWER = "답변이 기록되지 않았어요."

/** 질문에 평가가 없을 때의 짧은 안내. 평가를 아예 건너뛴 리포트인지에 따라 문구가 다르다. */
private fun ReportUiState.noRatingNotice() =
    if (contentEvaluated) "이 질문에는 AI 평가가 없어요." else "AI 내용 평가 없이 만든 리포트라 질문별 피드백이 없어요."

private fun ReportUiState.summaryText() = summary.ifBlank { "면접 결과를 정리했어요." }

/** 지표 카드 아래 설명. 기기에서 잰 값과 발화에서 센 값을 구분한다. */
private fun metricCaption(label: String) = when (label) {
    "평균 답변 시간" -> "질문당 평균"
    "정면 응시", "자세 안정" -> "기기 측정 평균"
    else -> "발화 구간 기준"
}

/** Figma A-F00/A-F01/A-F02, with the same question selection on phone and tablet. */
@Composable
fun ReportExperience(state: ReportUiState, actions: ReportActions) {
    var selected by rememberSaveable(state.meta) { mutableIntStateOf(state.initialQuestion.coerceIn(0, (state.questions.size - 1).coerceAtLeast(0))) }
    var detail by rememberSaveable(state.meta, state.phase) { mutableStateOf(state.phase == ReportPhase.Detail) }
    val tablet = AppTheme.formFactor == AppFormFactor.Tablet
    val question = state.questions.getOrNull(selected)
    if (!tablet && state.phase != ReportPhase.Loading) {
        PhoneReport(state, actions)
        return
    }
    BackHandler(detail) { detail = false }
    val feedback: @Composable () -> Unit = {
        if (!state.feedbackVisible) {
            AppInfoBanner("설정에서 연습 피드백 표시를 켜면 코칭 내용을 볼 수 있어요.")
        } else {
            QuestionNotes(question, state, sideBySide = false)
        }
    }
    AppNavigationShell(AppNavDestination.History, actions.onNavigate, sidebarFooter = { StandardSidebarFooter(state.userName) }) {
        AppPage(scrollKey = detail) {
            AppPageHeader(if(detail) "내 답변을 한 단계 더 구체적으로" else "면접을 마쳤어요. 이제 함께 돌아볼까요?",
                eyebrow = "INTERVIEW REPORT", subtitle = state.meta,
                trailing = { if(detail) AppBadge("분석 완료", tone = AppTone.Success) })
            if(state.phase == ReportPhase.Loading) {
                if (state.error != null) {
                    AppCard(style = AppCardStyle.Highlight) {
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("리포트를 만들지 못했어요", style = AppTheme.typography.title, color = AppTheme.colors.textPrimary)
                            Text(state.error, style = AppTheme.typography.bodySmall, color = AppTheme.colors.textSecondary)
                            AppButton("다시 시도", actions.onRetry, fullWidth = false)
                            if (state.canSkipEvaluation) {
                                AppButton("평가 없이 보기", actions.onViewWithoutEvaluation, variant = AppButtonVariant.Secondary, fullWidth = false)
                                Text("AI 내용 평가 없이 말하기·태도 지표로만 리포트를 만들어요.", style = AppTheme.typography.caption,
                                    color = AppTheme.colors.textSecondary)
                            }
                        }
                    }
                } else {
                    AppCard(style = AppCardStyle.Highlight) {
                        Column(Modifier.fillMaxWidth().height(132.dp), horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically)) {
                            AppWaveform()
                            Text("리포트를 만들고 있어요", style = AppTheme.typography.title, color = AppTheme.colors.textPrimary)
                            Text("답변 내용과 말하기 습관을 분석해 나만의 피드백을 정리하고 있어요.", style = AppTheme.typography.bodySmall, color = AppTheme.colors.textSecondary)
                        }
                    }
                    if(state.loadingSkeleton) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            repeat(if(tablet) 6 else 2) { AppCard(Modifier.weight(1f)) { SkeletonLines() } }
                        }
                        AppCard { Column(Modifier.height(260.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                            repeat(4) { SkeletonLines() }
                        } }
                    }
                    Text("잠시만 기다려주세요. 준비가 끝나면 리포트를 보여드릴게요.", style = AppTheme.typography.bodySmall,
                        color = AppTheme.colors.textSecondary, modifier = Modifier.align(Alignment.CenterHorizontally))
                }
            } else if(detail) {
                val transcript: @Composable () -> Unit = {
                    AppCard(spacing = 16.dp) {
                        AppCardHeader("Q%02d".format(question?.number ?: 1), trailing = {
                            AppBadge(if ((question?.depth ?: 0) > 0) "꼬리질문" else "기본 질문")
                        })
                        Text(question?.prompt.orEmpty(),
                            style = AppTheme.typography.title, color = AppTheme.colors.textPrimary)
                        AppCard(padding = 16.dp, spacing = 14.dp) {
                            Text("내 답변", style = AppTheme.typography.bodyStrong, color = AppTheme.colors.textPrimary)
                            question?.answerQuote?.let { AppQuoteBox(it) }
                                ?: Text(NO_ANSWER, style = AppTheme.typography.bodySmall, color = AppTheme.colors.textSecondary)
                        }
                    }
                }
                val coach: @Composable () -> Unit = { AppCard(spacing = 16.dp) {
                    AppCardHeader("다음 답변을 위한 피드백")
                    feedback()
                } }
                if(tablet) Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    Box(Modifier.weight(1.66f)) { transcript() }; Box(Modifier.weight(1f)) { coach() }
                } else { transcript(); coach() }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AppButton("종합 요약으로", { detail = false }, Modifier.weight(1f), variant = AppButtonVariant.Secondary)
                    AppButton("이 질문 다시 연습", { question?.let(actions.onRetryQuestion) }, Modifier.weight(1.5f))
                }
            } else {
                AppCard(style = AppCardStyle.Highlight, spacing = 12.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        AppMascot(MascotFace.SmileSoft, width = 80.dp)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            AppBadge("${state.verdictLabel} · ${state.overallScore}점",
                                tone = if (state.pass) AppTone.Primary else AppTone.Error, shape = AppBadgeShape.Pill)
                            Text("오늘의 피드백", style = AppTheme.typography.caption, color = AppTheme.colors.primary)
                            Text(if(state.feedbackVisible) state.summaryText() else "연습을 마쳤어요. 오늘의 관찰 지표를 확인해보세요.",
                                style = AppTheme.typography.title, color = AppTheme.colors.textPrimary)
                        }
                    }
                }
                if (!state.contentEvaluated) AppInfoBanner("AI 내용 평가 없이 말하기·태도 지표로만 만든 리포트예요.")
                val columns = if (tablet) 6 else 2
                state.speechMetrics.chunked(columns).forEach { row ->
                    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { (label, value) ->
                            val match = Regex("^([0-9:.]+)(.*)$").find(value)
                            AppMetricCard(label, match?.groupValues?.get(1) ?: value, Modifier.weight(1f).fillMaxHeight(),
                                unit = match?.groupValues?.get(2)?.ifBlank { null }, caption = metricCaption(label))
                        }
                        if (row.size < columns && (!tablet || state.speechMetrics.size > columns)) {
                            repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
                if (state.questions.isNotEmpty()) {
                    val list: @Composable () -> Unit = {
                        AppCard(spacing = 4.dp) {
                            AppCardHeader("질문별 피드백")
                            state.questions.forEachIndexed { index, q ->
                                AppQuestionRow(q.number, q.title, if(state.feedbackVisible) q.badge else "답변 보기", badgeTone = q.badgeTone,
                                    selected = index == selected, onClick = { selected = index })
                            }
                        }
                    }
                    val preview: @Composable () -> Unit = {
                        AppCard(spacing = 16.dp) {
                            AppCardHeader("Q%02d. ${question?.title.orEmpty()}".format(question?.number ?: 1), trailing = {
                                AppButton("자세히 보기", { detail = true }, variant = AppButtonVariant.Text, fullWidth = false)
                            })
                            question?.answerQuote?.let { AppQuoteBox(it, label = "내 답변") }
                                ?: Text(NO_ANSWER, style = AppTheme.typography.bodySmall, color = AppTheme.colors.textSecondary)
                            if(state.feedbackVisible) QuestionNotes(question, state, sideBySide = true)
                        }
                    }
                    if(tablet) Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        Box(Modifier.weight(1f)) { list() }; Box(Modifier.weight(1.9f)) { preview() }
                    } else { list(); preview() }
                }
                OverallFeedback(state, tablet)
                if(state.feedbackVisible) state.nextGoal?.let { AppCard {
                    Text("다음 연습의 목표", style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
                    Text(it, style = AppTheme.typography.bodyStrong, color = AppTheme.colors.primary)
                } }
            }
        }
    }
}

/** 한 질문의 잘한 점·보완할 점. 둘 다 없으면 평가가 없다는 안내만 보여 준다. */
@Composable
private fun QuestionNotes(question: ReportQuestion?, state: ReportUiState, sideBySide: Boolean) {
    val strength = question?.strength
    val improvement = question?.improvement
    if (strength == null && improvement == null) {
        AppInfoBanner(state.noRatingNotice())
    } else if (sideBySide) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            strength?.let { AppFeedbackCard("잘한 점", it, Modifier.weight(1f), tone = AppTone.Success) }
            improvement?.let { AppFeedbackCard("보완할 점", it, Modifier.weight(1f), tone = AppTone.Warning) }
        }
    } else {
        strength?.let { AppFeedbackCard("잘한 점", it, tone = AppTone.Success) }
        improvement?.let { AppFeedbackCard("보완할 점", it, tone = AppTone.Warning) }
    }
}

/** 면접 전체의 잘한 점·보완할 점. 피드백 표시를 껐거나 내용이 없으면 그리지 않는다. */
@Composable
private fun OverallFeedback(state: ReportUiState, wide: Boolean) {
    if (!state.feedbackVisible || (state.strengths.isEmpty() && state.improvements.isEmpty())) return
    val strengths = state.strengths.joinToString("\n") { "• $it" }
    val improvements = state.improvements.joinToString("\n") { "• $it" }
    AppCard(spacing = 12.dp) {
        AppCardHeader("종합 피드백")
        if (wide) Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            if (strengths.isNotEmpty()) AppFeedbackCard("잘한 점", strengths, Modifier.weight(1f), tone = AppTone.Success)
            if (improvements.isNotEmpty()) AppFeedbackCard("보완할 점", improvements, Modifier.weight(1f), tone = AppTone.Warning)
        } else {
            if (strengths.isNotEmpty()) AppFeedbackCard("잘한 점", strengths, tone = AppTone.Success)
            if (improvements.isNotEmpty()) AppFeedbackCard("보완할 점", improvements, tone = AppTone.Warning)
        }
    }
}

@Composable
private fun PhoneReport(state: ReportUiState, actions: ReportActions) {
    var selected by rememberSaveable { mutableIntStateOf(if (state.phase == ReportPhase.Detail && state.questions.isNotEmpty()) state.initialQuestion.coerceIn(0, state.questions.size - 1) else -1) }
    var showMetrics by rememberSaveable { mutableStateOf(false) }
    val summaryScroll = androidx.compose.foundation.rememberScrollState()
    val question = state.questions.getOrNull(selected)
    BackHandler(question != null) { selected = -1 }
    AppNavigationShell(AppNavDestination.History, actions.onNavigate) {
        if (question == null) {
            AppPage(pageScrollState = summaryScroll) {
                AppPageHeader("면접 결과", subtitle = state.meta)
                AppCard(style = AppCardStyle.Highlight) {
                    AppBadge("${state.verdictLabel} · ${state.overallScore}점",
                        tone = if (state.pass) AppTone.Primary else AppTone.Error, shape = AppBadgeShape.Pill)
                    AppCardHeader("핵심 피드백")
                    Text(if (state.feedbackVisible) state.summaryText() else "면접을 마쳤어요.", style = AppTheme.typography.bodyStrong)
                    if (state.feedbackVisible) state.nextGoal?.let { Text("다음 목표 · $it", style = AppTheme.typography.bodySmall) }
                }
                if (!state.contentEvaluated) AppInfoBanner("AI 내용 평가 없이 말하기·태도 지표로만 만든 리포트예요.")
                val recommended = state.questions.firstOrNull { it.improvement != null } ?: state.questions.firstOrNull()
                recommended?.let { AppButton("추천 질문 다시 연습", { actions.onRetryQuestion(it) }) }
                OverallFeedback(state, wide = false)
                if (state.questions.isNotEmpty()) {
                    AppCardHeader("질문별 피드백")
                    state.questions.forEachIndexed { index, item ->
                        AppCard(onClick = { selected = index }, padding = 12.dp) {
                            Text("Q${item.number} · ${item.title}", style = AppTheme.typography.bodyStrong)
                            if (state.feedbackVisible) Text(item.badge, style = AppTheme.typography.bodySmall, color = AppTheme.colors.textSecondary)
                        }
                    }
                }
                if (state.speechMetrics.isNotEmpty()) {
                    AppCardHeader("주요 지표")
                    state.speechMetrics.take(2).forEach { (label, value) -> MetricLine(label, value) }
                    if (state.speechMetrics.size > 2) {
                        AppButton(if (showMetrics) "상세 지표 접기" else "상세 지표 보기", { showMetrics = !showMetrics }, variant = AppButtonVariant.Secondary)
                        if (showMetrics) state.speechMetrics.drop(2).forEach { (label, value) -> MetricLine(label, value) }
                    }
                }
            }
        } else {
            AppPage {
                AppButton("종합 요약으로", { selected = -1 }, variant = AppButtonVariant.Text, fullWidth = false)
                AppPageHeader("질문 ${question.number}", subtitle = state.meta)
                Text(question.prompt, style = AppTheme.typography.title, color = AppTheme.colors.textPrimary)
                if ((question.depth) > 0) AppBadge("꼬리질문")
                if (state.feedbackVisible) {
                    question.improvement?.let { AppInfoBanner(it, title = "핵심 개선점", tone = AppTone.Warning) }
                    question.strength?.let { Text("잘한 점 · $it", style = AppTheme.typography.bodySmall) }
                    if (question.improvement == null && question.strength == null) AppInfoBanner(state.noRatingNotice())
                }
                AppButton("이 질문 다시 연습", { actions.onRetryQuestion(question) })
                Text("내 답변", style = AppTheme.typography.title)
                question.answerQuote?.let { AppQuoteBox(it) }
                    ?: Text(NO_ANSWER, style = AppTheme.typography.bodySmall, color = AppTheme.colors.textSecondary)
            }
        }
    }
}

@Composable
private fun MetricLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, Modifier.weight(1f), style = AppTheme.typography.bodySmall, color = AppTheme.colors.textSecondary)
        Text(value.replace(Regex("^([0-9:.]+)(.+)$"), "$1 $2"), style = AppTheme.typography.bodyStrong, color = AppTheme.colors.textPrimary)
    }
}

@Composable
private fun SkeletonLines() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf(.45f, .7f, .6f).forEach {
            Box(Modifier.fillMaxWidth(it).height(12.dp).background(AppTheme.colors.surfaceMuted, RoundedCornerShape(4.dp)))
        }
    }
}
