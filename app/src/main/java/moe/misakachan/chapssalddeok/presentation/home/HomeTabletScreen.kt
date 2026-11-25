package moe.misakachan.chapssalddeok.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import moe.misakachan.chapssalddeok.ui.component.layout.StandardSidebarFooter
import moe.misakachan.chapssalddeok.ui.component.layout.TabletNavigationShell
import moe.misakachan.chapssalddeok.ui.preview.PreviewTablet
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

/** 태블릿·폴더블(펼침) 홈: 사이드바 + 2열 카드 격자. 디자인 `홈.svg`를 따른다. */
@Composable
fun HomeTabletScreen(state: HomeUiState, actions: HomeActions) {
    TabletNavigationShell(
        selected = AppNavDestination.Home,
        onSelect = actions.onNavigate,
        sidebarFooter = { StandardSidebarFooter(state.userName, onSchedule = actions.onCheckSchedule) },
    ) {
        AppPage {
            AppPageHeader(
                title = if (state.userName.isBlank()) "오늘도 한 걸음 더 나아가볼까요?" else "${state.userName}님, 오늘도 한 걸음 더 나아가볼까요?",
                eyebrow = "MY INTERVIEW STUDIO",
                subtitle = state.welcomeMessage,
            )
            HomeLoadStatus(state, actions.onRetry)
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                HeroCard(actions.onStartInterview, Modifier.weight(1.9f).fillMaxHeight())
                ResumeCard(state.resume, actions.onManageResume, Modifier.weight(1f).fillMaxHeight())
            }
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                PracticeCard(state.practice, actions.onOpenReport, Modifier.weight(1.9f).fillMaxHeight())
                CallCard(state.nextCall, actions.onCheckSchedule, Modifier.weight(1f).fillMaxHeight())
            }
        }
    }
}

@Composable
private fun HeroCard(onStart: () -> Unit, modifier: Modifier) {
    AppCard(modifier, style = AppCardStyle.Highlight, spacing = 16.dp) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("이력서 기반 AI 모의면접", style = AppTheme.typography.caption, color = AppTheme.colors.primary)
                Text("실전처럼 연습하고,\n나다운 답변을 찾아보세요.", style = AppTheme.typography.headline, color = AppTheme.colors.textPrimary)
                Text("내 경험을 읽은 AI 면접관이 꼬리질문까지 이어가요.", style = AppTheme.typography.bodySmall, color = AppTheme.colors.textSecondary)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    AppButton("모의면접 시작하기", onStart, fullWidth = false)
                    Text("약 10분 · 질문 5개", style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
                }
            }
            moe.misakachan.chapssalddeok.ui.component.InterviewHeroIllustration(200.dp)
        }
    }
}

@Composable
private fun ResumeCard(resume: HomeResume?, onManage: () -> Unit, modifier: Modifier) {
    AppCard(modifier, spacing = 14.dp) {
        AppCardHeader("내 이력서", trailing = {
            AppButton("관리하기", onManage, variant = AppButtonVariant.Text, size = AppButtonSize.Small, fullWidth = false)
        })
        if (resume == null) {
            EmptyState("이력서를 올리면 내 경험으로 질문해요.", face = MascotFace.Calm)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(Modifier.size(48.dp).background(AppTheme.colors.primarySoft, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                    AppIcon(AppIcons.Document, tint = AppTheme.colors.primary)
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(resume.fileName, style = AppTheme.typography.bodyStrong, color = AppTheme.colors.textPrimary)
                    Text(resume.meta, style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { resume.tags.forEach { AppBadge(it, tone = AppTone.Primary) } }
            if (resume.note != null) Text(resume.note, style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
        }
    }
}

@Composable
private fun PracticeCard(practice: HomePractice?, onOpenReport: () -> Unit, modifier: Modifier) {
    AppCard(modifier, spacing = 14.dp) {
        AppCardHeader("지난 연습, 이렇게 달라졌어요", trailing = if (practice == null) null else ({
            AppButton("리포트 보기", onOpenReport, variant = AppButtonVariant.Text, size = AppButtonSize.Small, fullWidth = false)
        }))
        if (practice == null) {
            EmptyState("첫 연습을 마치면 변화를 보여드려요.", face = MascotFace.SmallSmile)
        } else {
            Text(practice.subtitle, style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                practice.metrics.forEach { m ->
                    AppMetricCard(m.label, m.value, Modifier.weight(1f), unit = m.unit, delta = m.delta, caption = m.caption)
                }
            }
            if (practice.tip != null) AppInfoBanner(practice.tipDetail.orEmpty(), title = practice.tip, tone = AppTone.Neutral, icon = AppIcons.Mic)
        }
    }
}

@Composable
private fun CallCard(call: HomeCall?, onCheck: () -> Unit, modifier: Modifier) {
    AppCard(modifier, spacing = 14.dp) {
        AppCardHeader("다가오는 전화면접", trailing = { if (call != null) AppBadge("예약됨", tone = AppTone.Primary, shape = AppBadgeShape.Pill) })
        if (call == null) {
            EmptyState("예약한 전화면접이 없어요.", face = MascotFace.Calm)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Column(
                    Modifier.size(56.dp).background(AppTheme.colors.primarySoft, RoundedCornerShape(14.dp)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(call.month, style = AppTheme.typography.caption, color = AppTheme.colors.primary)
                    Text(call.day, style = AppTheme.typography.title, color = AppTheme.colors.primary)
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(call.time, style = AppTheme.typography.bodyStrong, color = AppTheme.colors.textPrimary)
                    Text(call.detail, style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
                }
            }
            Text("예약한 시간 안에 전화처럼 알려드려요.\n조용한 곳에서 면접을 받아보세요.", style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
            Box(Modifier.weight(1f, fill = true))
            AppButton("예약 확인하기", onCheck, variant = AppButtonVariant.Secondary)
        }
    }
}

@PreviewTablet
@Composable
private fun HomeTabletPreview() {
    ChapssalddeokTheme(AppFormFactor.Tablet) { HomeTabletScreen(sampleHomeState, HomeActions()) }
}

@PreviewTablet
@Composable
private fun HomeTabletEmptyPreview() {
    ChapssalddeokTheme(AppFormFactor.Tablet) { HomeTabletScreen(emptyHomeState, HomeActions()) }
}
