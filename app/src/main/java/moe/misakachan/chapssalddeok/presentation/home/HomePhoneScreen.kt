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
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import moe.misakachan.chapssalddeok.presentation.account.ProfileInitial
import moe.misakachan.chapssalddeok.ui.component.AppLogo
import moe.misakachan.chapssalddeok.ui.component.layout.LocalSampleProfile
import moe.misakachan.chapssalddeok.ui.component.layout.LocalSampleSettings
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
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                AppLogo(Modifier.weight(1f))
                IconButton(onClick = LocalSampleSettings.current) {
                    AppIcon(AppIcons.Settings, tint = AppTheme.colors.textSecondary, contentDescription = "설정")
                }
                IconButton(
                    onClick = LocalSampleProfile.current,
                    modifier = Modifier.semantics { contentDescription = "마이페이지" },
                ) {
                    ProfileInitial(state.userName, 36.dp)
                }
            }
            AppPageHeader(
                title = if (state.userName.isBlank()) "찹쌀떡" else "${state.userName}님, 안녕하세요",
            )
            HomeLoadStatus(state, actions.onRetry)
            AppCard(style = AppCardStyle.Highlight, spacing = 14.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("이력서로 면접 연습", style = AppTheme.typography.title, color = AppTheme.colors.textPrimary)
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
    ChapssalddeokTheme(AppFormFactor.Phone) { HomePhoneScreen(sampleHomeState, HomeActions()) }
}

@PreviewPhone
@Composable
private fun HomePhoneEmptyPreview() {
    ChapssalddeokTheme(AppFormFactor.Phone) { HomePhoneScreen(emptyHomeState, HomeActions()) }
}
