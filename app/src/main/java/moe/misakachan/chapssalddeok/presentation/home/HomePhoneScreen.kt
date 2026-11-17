package moe.misakachan.chapssalddeok.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
import moe.misakachan.chapssalddeok.ui.component.MascotFace
import moe.misakachan.chapssalddeok.ui.component.layout.AppNavDestination
import moe.misakachan.chapssalddeok.ui.component.layout.PhoneNavigationShell
import moe.misakachan.chapssalddeok.ui.preview.PreviewPhone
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
                title = if (state.userName.isBlank()) "오늘도 한 걸음 더 나아가볼까요?" else "${state.userName}님, 오늘도 한 걸음 더 나아가볼까요?",
                eyebrow = "MY INTERVIEW STUDIO",
                subtitle = state.welcomeMessage,
            )
            AppCard(style = AppCardStyle.Highlight, spacing = 14.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("이력서 기반 AI 모의면접", style = AppTheme.typography.caption, color = AppTheme.colors.primary)
                        Text("실전처럼 연습하고,\n나다운 답변을 찾아보세요.", style = AppTheme.typography.title, color = AppTheme.colors.textPrimary)
                    }
                    moe.misakachan.chapssalddeok.ui.component.InterviewHeroIllustration(100.dp)
                }
                AppButton("모의면접 시작하기", actions.onStartInterview)
                Text("약 10분 · 질문 5개", style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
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
        AppCardHeader("지난 연습, 이렇게 달라졌어요", trailing = {
            AppButton("리포트", onOpenReport, variant = AppButtonVariant.Text, size = AppButtonSize.Small, fullWidth = false)
        })
        if (practice == null) {
            EmptyState("첫 연습을 마치면 변화를 보여드려요.", face = MascotFace.SmallSmile)
        } else {
            Text(practice.subtitle, style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
            // 폰은 지표를 세로로 쌓는다(한 칸이 너무 좁아서)
            practice.metrics.forEach { m ->
                AppMetricCard(m.label, m.value, Modifier.fillMaxWidth(), unit = m.unit, delta = m.delta, caption = m.caption)
            }
            if (practice.tip != null) AppInfoBanner(practice.tipDetail.orEmpty(), title = practice.tip, icon = AppIcons.Mic)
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
    ChapssalddeokTheme(AppFormFactor.Phone) { HomePhoneScreen(sampleHomeState, HomeActions()) }
}

@PreviewPhone
@Composable
private fun HomePhoneEmptyPreview() {
    ChapssalddeokTheme(AppFormFactor.Phone) { HomePhoneScreen(emptyHomeState, HomeActions()) }
}
