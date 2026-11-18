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
import kotlinx.coroutines.delay
import moe.misakachan.chapssalddeok.ui.component.*
import moe.misakachan.chapssalddeok.ui.component.layout.*
import moe.misakachan.chapssalddeok.ui.theme.*

enum class ReportPhase { Loading, Summary, Detail }

/** Figma A-F00/A-F01/A-F02, with the same question selection on phone and tablet. */
@Composable
fun ReportExperience(state: ReportUiState, actions: ReportActions) {
    var selected by rememberSaveable(state.meta) { mutableIntStateOf(if(state.questions.size > 1) 1 else 0) }
    var detail by rememberSaveable(state.meta, state.phase) { mutableStateOf(state.phase == ReportPhase.Detail) }
    var playing by rememberSaveable { mutableStateOf(false) }
    var playSeconds by rememberSaveable { mutableIntStateOf(36) }
    val tablet = AppTheme.formFactor == AppFormFactor.Tablet
    val question = state.questions.getOrNull(selected)
    if (!tablet && state.phase != ReportPhase.Loading) {
        PhoneReport(state, actions)
        return
    }
    BackHandler(detail) { detail = false; playing = false }
    LaunchedEffect(playing) {
        while(playing) {
            delay(1000)
            playSeconds = (playSeconds + 1).coerceAtMost(84)
            if(playSeconds == 84) playing = false
        }
    }
    val feedback: @Composable () -> Unit = {
        if(state.feedbackVisible) {
            AppFeedbackCard("잘한 점", question?.strength ?: state.strengths.joinToString("\n"), tone = AppTone.Success)
            AppFeedbackCard("보완할 점 · 역할의 구체성", question?.improvement ?: state.improvements.joinToString("\n"), tone = AppTone.Warning)
            AppCard(style = AppCardStyle.Highlight) {
                Text("이렇게 다시 말해보세요", style = AppTheme.typography.label, color = AppTheme.colors.primary)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("1. 내가 발견한 문제와 원인\n2. 직접 내린 결정과 선택한 이유\n3. 실행한 작업과 확인 가능한 결과",
                        Modifier.weight(1f), style = AppTheme.typography.body, color = AppTheme.colors.textPrimary)
                    AppMascot(MascotFace.SmileSoft, width = 68.dp)
                }
            }
            Text("실제로 경험한 내용과 확인 가능한 수치만 사용해서 답변을 보완해주세요.", style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
        } else AppInfoBanner("설정에서 연습 피드백 표시를 켜면 코칭 내용을 볼 수 있어요.")
    }
    AppNavigationShell(AppNavDestination.History, actions.onNavigate, sidebarFooter = { StandardSidebarFooter(state.userName) }) {
        AppPage(scrollKey = detail) {
            AppPageHeader(if(detail) "내 답변을 한 단계 더 구체적으로" else "면접을 마쳤어요. 이제 함께 돌아볼까요?",
                eyebrow = "INTERVIEW REPORT", subtitle = state.meta,
                trailing = { if(detail) AppBadge("분석 완료", tone = AppTone.Success) })
            if(state.phase == ReportPhase.Loading) {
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
            } else if(detail) {
                val transcript: @Composable () -> Unit = {
                    AppCard(spacing = 16.dp) {
                        AppCardHeader("Q%02d · 프로젝트 경험".format(question?.number ?: 1), trailing = { AppBadge("기본 질문") })
                        Text(question?.prompt.orEmpty(),
                            style = AppTheme.typography.title, color = AppTheme.colors.textPrimary)
                        AppCard(style = AppCardStyle.Soft, padding = 14.dp) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                AppButton(if(playing) "일시정지" else "답변 듣기", { if(playSeconds == 84) playSeconds = 0; playing = !playing },
                                    variant = AppButtonVariant.Secondary, size = AppButtonSize.Small, fullWidth = false)
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(Modifier.fillMaxWidth().height(4.dp).background(AppTheme.colors.divider)) {
                                        Box(Modifier.fillMaxWidth(playSeconds / 84f).fillMaxHeight().background(AppTheme.colors.primary))
                                    }
                                    Text("%02d:%02d / 01:24 · 샘플 재생".format(playSeconds / 60, playSeconds % 60), style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
                                }
                            }
                        }
                        AppCard(padding = 16.dp, spacing = 14.dp) {
                            Text("내 답변", style = AppTheme.typography.bodyStrong, color = AppTheme.colors.textPrimary)
                            Text("00:00   앱 개발 중 화면 상태가 유지되지 않는 문제가 있었습니다.", style = AppTheme.typography.bodySmall, color = AppTheme.colors.textSecondary)
                            AppQuoteBox(question?.answerQuote ?: "제 역할과 실행, 결과를 중심으로 설명했습니다.", label = "00:36–00:52 · 피드백 근거 구간")
                            Text("00:53   이후 오류가 줄어들었고, 협업의 중요성을 배웠습니다.", style = AppTheme.typography.bodySmall, color = AppTheme.colors.textSecondary)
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
                    AppButton("종합 요약으로", { detail = false; playing = false }, Modifier.weight(1f), variant = AppButtonVariant.Secondary)
                    AppButton("이 질문 다시 연습", { question?.let(actions.onRetryQuestion) }, Modifier.weight(1.5f))
                }
            } else {
                AppCard(style = AppCardStyle.Highlight, spacing = 12.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        AppMascot(MascotFace.SmileSoft, width = 80.dp)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("오늘의 피드백", style = AppTheme.typography.caption, color = AppTheme.colors.primary)
                            Text(if(state.feedbackVisible) state.summary else "연습을 마쳤어요. 오늘의 관찰 지표를 확인해보세요.",
                                style = AppTheme.typography.title, color = AppTheme.colors.textPrimary)
                            if(state.feedbackVisible) Text("간투사는 지난번보다 줄었어요. 직접 내린 결정과 결과를 덧붙이면 더 좋아요.",
                                style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
                        }
                    }
                }
                state.speechMetrics.chunked(if(tablet) 6 else 2).forEach { row ->
                    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { (label, value) ->
                            val match = Regex("^([0-9:.]+)(.*)$").find(value)
                            AppMetricCard(label, match?.groupValues?.get(1) ?: value, Modifier.weight(1f).fillMaxHeight(),
                                unit = match?.groupValues?.get(2)?.ifBlank { null }, caption = if(label == "평균 답변 시간") "질문당 평균" else "발화 구간 기준")
                        }
                        if(!tablet && row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                val list: @Composable () -> Unit = {
                    AppCard(spacing = 4.dp) {
                        AppCardHeader("질문별 피드백")
                        state.questions.forEachIndexed { index, q ->
                            AppQuestionRow(q.number, q.title, if(state.feedbackVisible) q.badge else "답변 보기", badgeTone = q.badgeTone,
                                selected = index == selected, onClick = { selected = index; playing = false })
                        }
                    }
                }
                val preview: @Composable () -> Unit = {
                    AppCard(spacing = 16.dp) {
                        AppCardHeader("Q%02d. ${question?.title.orEmpty()}".format(question?.number ?: 1), trailing = {
                            AppButton("자세히 보기", { detail = true }, variant = AppButtonVariant.Text, fullWidth = false)
                        })
                        AppQuoteBox(question?.answerQuote ?: "제 역할과 실행, 결과를 중심으로 설명했습니다.", label = "내 답변 · 00:36–00:52")
                        if(state.feedbackVisible) {
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                AppFeedbackCard("잘한 점", question?.strength ?: state.strengths.joinToString("\n"), Modifier.weight(1f), tone = AppTone.Success)
                                AppFeedbackCard("보완할 점", question?.improvement ?: state.improvements.joinToString("\n"), Modifier.weight(1f), tone = AppTone.Warning)
                            }
                        }
                    }
                }
                if(tablet) Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    Box(Modifier.weight(1f)) { list() }; Box(Modifier.weight(1.9f)) { preview() }
                } else { list(); preview() }
                if(state.feedbackVisible) state.nextGoal?.let { AppCard {
                    Text("다음 연습의 목표", style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
                    Text(it, style = AppTheme.typography.bodyStrong, color = AppTheme.colors.primary)
                } }
            }
        }
    }
}

@Composable
private fun PhoneReport(state: ReportUiState, actions: ReportActions) {
    var selected by rememberSaveable { mutableIntStateOf(if (state.phase == ReportPhase.Detail && state.questions.size > 1) 1 else -1) }
    var showMetrics by rememberSaveable { mutableStateOf(false) }
    val summaryScroll = androidx.compose.foundation.rememberScrollState()
    val question = state.questions.getOrNull(selected)
    BackHandler(question != null) { selected = -1 }
    AppNavigationShell(AppNavDestination.History, actions.onNavigate) {
        if (question == null) {
            AppPage(pageScrollState = summaryScroll) {
                AppPageHeader("면접 결과", subtitle = state.meta)
                AppCard(style = AppCardStyle.Highlight) {
                    AppCardHeader("핵심 피드백")
                    Text(if (state.feedbackVisible) state.summary else "면접을 마쳤어요.", style = AppTheme.typography.bodyStrong)
                    if (state.feedbackVisible) state.nextGoal?.let { Text(it, style = AppTheme.typography.bodySmall) }
                }
                val recommended = state.questions.firstOrNull { it.improvement != null } ?: state.questions.firstOrNull()
                recommended?.let { AppButton("추천 질문 다시 연습", { actions.onRetryQuestion(it) }) }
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
            var expanded by rememberSaveable(selected) { mutableStateOf(false) }
            var playing by rememberSaveable(selected) { mutableStateOf(false) }
            var seconds by rememberSaveable(selected) { mutableIntStateOf(36) }
            LaunchedEffect(playing) {
                while (playing && seconds < 84) {
                    delay(1000)
                    seconds++
                }
                if (seconds == 84) playing = false
            }
            AppPage {
                AppButton("종합 요약으로", { selected = -1 }, variant = AppButtonVariant.Text, fullWidth = false)
                AppPageHeader("질문 ${question.number}", subtitle = state.meta)
                Text(question.prompt, style = AppTheme.typography.title, color = AppTheme.colors.textPrimary)
                if (state.feedbackVisible) {
                    val improvement = question.improvement ?: state.improvements.firstOrNull()
                    improvement?.let { AppInfoBanner(it, title = "핵심 개선점", tone = AppTone.Warning) }
                    question.strength?.let { Text("잘한 점 · $it", style = AppTheme.typography.bodySmall) }
                }
                AppButton("이 질문 다시 연습", { playing = false; actions.onRetryQuestion(question) })
                Text("내 답변", style = AppTheme.typography.title)
                Text("%02d:%02d / 01:24 · 샘플 타임라인".format(seconds / 60, seconds % 60), style = AppTheme.typography.bodySmall)
                androidx.compose.material3.LinearProgressIndicator(progress = { seconds / 84f }, modifier = Modifier.fillMaxWidth())
                AppButton(if (playing) "일시정지" else "샘플 답변 재생", {
                    if (seconds == 84) seconds = 0
                    playing = !playing
                }, variant = AppButtonVariant.Secondary)
                AppButton(if (expanded) "답변 전문 접기" else "답변 전문 펼치기", { expanded = !expanded }, variant = AppButtonVariant.Text)
                if (expanded) {
                    if (question.prompt.startsWith("앱 개발 과정에서 가장 어려웠던 문제")) {
                        Text("00:00 · 앱 개발 중 화면 상태가 유지되지 않는 문제가 있었습니다.", style = AppTheme.typography.bodySmall)
                    }
                    AppQuoteBox(question.answerQuote.orEmpty(), label = "00:36–00:52 · 샘플 답변")
                    AppButton("근거 구간으로 이동", { seconds = 36 }, variant = AppButtonVariant.Text)
                    if (question.prompt.startsWith("앱 개발 과정에서 가장 어려웠던 문제")) {
                        Text("00:53 · 이후 오류가 줄어들었고, 협업의 중요성을 배웠습니다.", style = AppTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, Modifier.weight(1f), style = AppTheme.typography.bodySmall, color = AppTheme.colors.textSecondary)
        Text(value, style = AppTheme.typography.bodyStrong, color = AppTheme.colors.textPrimary)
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
