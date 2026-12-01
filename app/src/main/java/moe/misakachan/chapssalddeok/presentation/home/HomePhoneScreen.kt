package moe.misakachan.chapssalddeok.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import moe.misakachan.chapssalddeok.ui.component.AppBadge
import moe.misakachan.chapssalddeok.ui.component.AppBadgeShape
import moe.misakachan.chapssalddeok.ui.component.AppButton
import moe.misakachan.chapssalddeok.ui.component.AppButtonSize
import moe.misakachan.chapssalddeok.ui.component.AppButtonVariant
import moe.misakachan.chapssalddeok.ui.component.AppCard
import moe.misakachan.chapssalddeok.ui.component.AppCardHeader
import moe.misakachan.chapssalddeok.ui.component.AppCardStyle
import moe.misakachan.chapssalddeok.ui.component.AppIcon
import moe.misakachan.chapssalddeok.ui.component.AppIcons
import moe.misakachan.chapssalddeok.ui.component.AppInfoBanner
import moe.misakachan.chapssalddeok.ui.component.AppMascot
import moe.misakachan.chapssalddeok.ui.component.AppMetricCard
import moe.misakachan.chapssalddeok.ui.component.AppPage
import moe.misakachan.chapssalddeok.ui.component.AppPageHeader
import moe.misakachan.chapssalddeok.ui.component.AppTone
import moe.misakachan.chapssalddeok.ui.component.EmptyState
import moe.misakachan.chapssalddeok.ui.component.InterviewHeroIllustration
import moe.misakachan.chapssalddeok.ui.component.MascotFace
import moe.misakachan.chapssalddeok.ui.component.layout.AppNavDestination
import moe.misakachan.chapssalddeok.ui.component.layout.PhoneNavigationShell
import moe.misakachan.chapssalddeok.ui.preview.PreviewPhone
import moe.misakachan.chapssalddeok.ui.preview.PhonePreviewFrame
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

/**
 * 폰 홈: 하단 내비게이션 + 한 줄로 쌓은 카드.
 * 폰용 시안이 아직 없어서 태블릿 시안을 1열로 재배치한 임시 구성이다.
 */
@Composable
fun HomePhoneScreen(state: HomeUiState, actions: HomeActions) {
    PhoneNavigationShell(selected = AppNavDestination.Home, onSelect = actions.onNavigate) {
        AppPage {
            AppPageHeader(
                title = if (state.userName.isBlank()) "찹쌀떡" else "${state.userName}님, 안녕하세요",
            )
            HomeLoadStatus(state, actions.onRetry)
            AppCard(style = AppCardStyle.Featured, padding = 20.dp, spacing = 12.dp) {
                val titleStyle = AppTheme.typography.title.copy(fontSize = 18.sp, lineHeight = 25.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                val titleSecondLine = "나다운 답변을 찾아보세요."
                val textMeasurer = rememberTextMeasurer()
                val titleLineWidth = with(LocalDensity.current) {
                    textMeasurer.measure(titleSecondLine, style = titleStyle, softWrap = false).size.width.toDp()
                }
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val narrowTitle = maxWidth < 82.dp + 8.dp + titleLineWidth
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                "이력서 기반 AI 모의면접",
                                style = AppTheme.typography.eyebrow.copy(fontSize = 10.sp, lineHeight = 15.sp, letterSpacing = 0.sp),
                                color = AppTheme.colors.primary,
                            )
                            Text(
                                if (narrowTitle) "실전처럼 연습하고,\n나다운 답변을\n찾아보세요." else "실전처럼 연습하고,\n$titleSecondLine",
                                style = titleStyle,
                                color = AppTheme.colors.textPrimary,
                            )
                            Text(
                                "내 경험을 읽은 AI 면접관이\n꼬리질문까지 이어가요.",
                                style = AppTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 16.sp),
                                color = AppTheme.colors.textSecondary,
                            )
                        }
                        InterviewHeroIllustration(82.dp)
                    }
                }
                AppButton("모의면접 시작하기", actions.onStartInterview, Modifier.heightIn(min = 48.dp), size = AppButtonSize.Small)
            }
            ResumeSection(state.resume, actions.onManageResume)
            PracticeSection(state.practice, actions.onOpenReport)
            CallSection(state.nextCall, actions.onCheckSchedule)
        }
    }
}

@Composable
private fun ResumeSection(resume: HomeResume?, onManage: () -> Unit) {
    AppCard(spacing = 12.dp) {
        AppCardHeader("내 이력서", trailing = {
            AppButton("관리하기", onManage, variant = AppButtonVariant.Text, size = AppButtonSize.Small, fullWidth = false)
        })
        if (resume == null) {
            EmptyState("이력서를 올리면 내 경험으로 질문해요.", face = MascotFace.Calm)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(44.dp).background(AppTheme.colors.primarySoft, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                    AppIcon(AppIcons.Document, tint = AppTheme.colors.primary)
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(resume.fileName, style = AppTheme.typography.bodyStrong, color = AppTheme.colors.textPrimary)
                    Text(resume.meta, style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { resume.tags.forEach { AppBadge(it, tone = AppTone.Primary) } }
        }
    }
}

@Composable
private fun PracticeSection(practice: HomePractice?, onOpenReport: () -> Unit) {
    AppCard(spacing = 12.dp) {
        AppCardHeader("지난 연습", trailing = if (practice == null) null else ({
            AppButton("리포트", onOpenReport, variant = AppButtonVariant.Text, size = AppButtonSize.Small, fullWidth = false)
        }))
        if (practice == null) {
            EmptyState("첫 연습을 마치면 변화를 보여드려요.", face = MascotFace.SmallSmile)
        } else {
            Text(practice.subtitle, style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                practice.metrics.take(2).forEach { metric ->
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(metric.label, style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
                        Text(listOfNotNull(metric.value, metric.unit).joinToString(" "), style = AppTheme.typography.bodyStrong, color = AppTheme.colors.textPrimary)
                    }
                }
            }
            practice.tip?.let { Text(it, style = AppTheme.typography.bodySmall, color = AppTheme.colors.textPrimary) }
        }
    }
}

@Composable
private fun CallSection(call: HomeCall?, onCheck: () -> Unit) {
    AppCard(spacing = 12.dp) {
        AppCardHeader("다가오는 전화면접", trailing = { if (call != null) AppBadge("예약됨", tone = AppTone.Primary, shape = AppBadgeShape.Pill) })
        if (call == null) {
            EmptyState("예약한 전화면접이 없어요.", face = MascotFace.Calm)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(
                    Modifier.size(52.dp).background(AppTheme.colors.primarySoft, RoundedCornerShape(14.dp)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(call.month, style = AppTheme.typography.caption, color = AppTheme.colors.primary)
                    Text(call.day, style = AppTheme.typography.subtitle, color = AppTheme.colors.primary)
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(call.time, style = AppTheme.typography.bodyStrong, color = AppTheme.colors.textPrimary)
                    Text(call.detail, style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
                }
            }
            AppButton("예약 확인하기", onCheck, Modifier.fillMaxWidth(), variant = AppButtonVariant.Secondary)
        }
    }
}

@PreviewPhone
@Composable
private fun HomePhonePreview() {
    ChapssalddeokTheme(AppFormFactor.Phone) { PhonePreviewFrame { HomePhoneScreen(sampleHomeState, HomeActions()) } }
}

@PreviewPhone
@Composable
private fun HomePhoneEmptyPreview() {
    ChapssalddeokTheme(AppFormFactor.Phone) { PhonePreviewFrame { HomePhoneScreen(emptyHomeState, HomeActions()) } }
}
