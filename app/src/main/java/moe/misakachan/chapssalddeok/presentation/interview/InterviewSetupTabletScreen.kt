package moe.misakachan.chapssalddeok.presentation.interview

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.component.AppBadge
import moe.misakachan.chapssalddeok.ui.component.AppButton
import moe.misakachan.chapssalddeok.ui.component.AppButtonSize
import moe.misakachan.chapssalddeok.ui.component.AppButtonVariant
import moe.misakachan.chapssalddeok.ui.component.AppCameraPreview
import moe.misakachan.chapssalddeok.ui.component.AppCard
import moe.misakachan.chapssalddeok.ui.component.AppCardHeader
import moe.misakachan.chapssalddeok.ui.component.AppDropdown
import moe.misakachan.chapssalddeok.ui.component.AppFieldStyle
import moe.misakachan.chapssalddeok.ui.component.AppIcon
import moe.misakachan.chapssalddeok.ui.component.AppIcons
import moe.misakachan.chapssalddeok.ui.component.AppInfoBanner
import moe.misakachan.chapssalddeok.ui.component.AppLevelMeter
import moe.misakachan.chapssalddeok.ui.component.AppOptionCardGroup
import moe.misakachan.chapssalddeok.ui.component.AppOptionCardOption
import moe.misakachan.chapssalddeok.ui.component.AppPage
import moe.misakachan.chapssalddeok.ui.component.AppPageHeader
import moe.misakachan.chapssalddeok.ui.component.AppSegmentedTabs
import moe.misakachan.chapssalddeok.ui.component.AppSwitchRow
import moe.misakachan.chapssalddeok.ui.component.AppTabOption
import moe.misakachan.chapssalddeok.ui.component.AppTextField
import moe.misakachan.chapssalddeok.ui.component.AppTone
import moe.misakachan.chapssalddeok.ui.component.layout.AppNavDestination
import moe.misakachan.chapssalddeok.ui.component.layout.StandardSidebarFooter
import moe.misakachan.chapssalddeok.ui.component.layout.TabletNavigationShell
import moe.misakachan.chapssalddeok.ui.preview.PreviewTablet
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

private val modeOptions = listOf(
    AppOptionCardOption(InterviewModeOption.REAL, "실전 모드", "음성 질문만 · 시간 표시 없음 · 일시정지 없음"),
    AppOptionCardOption(InterviewModeOption.PRACTICE, "연습 모드", "음성 + 글씨 질문 · 시간 표시 · 일시정지 가능"),
)

private val lengthOptions = InterviewLength.entries.map {
    AppOptionCardOption(it, "${it.minutes}분", "약 질문 ${it.questions}개")
}

/** 태블릿·폴더블 면접 설정: 위에 진행 모드, 아래 왼쪽에 면접 조건, 오른쪽에 환경 점검, 맨 아래 시작 줄. 디자인 `A-S01`을 따른다. */
@Composable
fun InterviewSetupTabletScreen(state: InterviewSetupUiState, actions: InterviewSetupActions) {
    TabletNavigationShell(
        selected = AppNavDestination.Interview,
        onSelect = actions.onNavigate,
        sidebarFooter = { StandardSidebarFooter(state.userName) },
    ) {
        AppPage {
            AppPageHeader(
                title = "나에게 맞는 면접을 준비해볼까요?",
                eyebrow = "INTERVIEW SETUP",
                subtitle = "면접 조건을 고르고, 카메라와 마이크를 확인하면 준비 끝이에요.",
            )
            Text("진행 모드", style = AppTheme.typography.label, color = AppTheme.colors.textPrimary)
            AppOptionCardGroup(modeOptions, state.mode, actions.onModeChange)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                AppCard(Modifier.weight(1.4f), spacing = 18.dp) {
                    AppCardHeader("면접 조건", trailing = { AppBadge("이력서 맞춤 질문") })
                    AppDropdown(
                        options = state.resumes.map { it.toDropdownOption() },
                        selected = state.selectedResumeId,
                        onSelected = { id -> state.resumes.firstOrNull { it.id == id }?.let(actions.onSelectResume) },
                        label = "사용할 이력서",
                    )
                    AppTextField(state.jobRole, actions.onJobRoleChange, label = "지원 직무", placeholder = "예: 안드로이드 개발", style = AppFieldStyle.Filled)
                    Text("진행 시간", style = AppTheme.typography.label, color = AppTheme.colors.textPrimary)
                    AppOptionCardGroup(lengthOptions, state.length, actions.onLengthChange)
                    AppSwitchRow(
                        "꼬리질문으로 더 깊게 연습하기", state.followUp, actions.onFollowUpChange,
                        description = "내 답변에 따라 최대 2단계까지 질문이 이어져요.",
                    )
                    if (state.mode == InterviewModeOption.PRACTICE) {
                        AppInfoBanner("연습 모드에서는 질문 글씨, 시간, 일시정지를 사용할 수 있어요.", icon = AppIcons.Mic)
                    }
                }
                AppCard(Modifier.weight(1f), spacing = 14.dp) {
                    AppCardHeader("면접 환경 점검", trailing = {
                        if (state.environment.cameraError == null && state.environment.cameraReady) AppBadge("준비 완료", tone = AppTone.Success)
                    })
                    AppSegmentedTabs(
                        listOf(AppTabOption(InterviewMedia.VIDEO, "영상 면접", AppIcons.Camera), AppTabOption(InterviewMedia.VOICE, "음성 면접", AppIcons.Mic)),
                        state.media, actions.onMediaChange,
                    )
                    if (state.media == InterviewMedia.VIDEO) {
                        AppCameraPreview(
                            guide = true,
                            message = state.environment.cameraError ?: "얼굴과 어깨가 화면에 보이도록 맞춰주세요",
                        )
                        EnvironmentStatus(state.environment.cameraReady, state.environment.cameraError)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppIcon(AppIcons.Mic, tint = AppTheme.colors.primary, size = 20.dp)
                        Text("마이크 입력 확인", Modifier.weight(1f), style = AppTheme.typography.bodyStrong, color = AppTheme.colors.textPrimary)
                        if (state.environment.micDetected) Text("입력 감지됨", style = AppTheme.typography.caption, color = AppTheme.colors.success)
                    }
                    AppLevelMeter(state.environment.micLevel)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("짧게 말한 뒤 소리를 확인해보세요.", Modifier.weight(1f), style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
                        AppButton("녹음 테스트", actions.onTestRecording, variant = AppButtonVariant.Secondary, size = AppButtonSize.Small, fullWidth = false)
                    }
                    state.environment.notice?.let { AppInfoBanner(it, tone = AppTone.Primary) }
                }
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .border(1.dp, AppTheme.colors.border, RoundedCornerShape(AppTheme.dimens.cardRadius))
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    val media = if (state.media == InterviewMedia.VIDEO) "영상 면접" else "음성 면접"
                    Text("$media · 기본 질문 ${state.length.questions}개 · 약 ${state.length.minutes}분", style = AppTheme.typography.bodyStrong, color = AppTheme.colors.textPrimary)
                    Text("${state.jobRole.ifBlank { "직무 미입력" }} · 꼬리질문 ${if (state.followUp) "켜짐" else "꺼짐"}", style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
                }
                AppButton("홈으로", actions.onHome, variant = AppButtonVariant.Secondary, fullWidth = false)
                AppButton("면접 시작하기", actions.onStart, enabled = state.canStart, fullWidth = false)
            }
        }
    }
}

@Composable
internal fun EnvironmentStatus(ready: Boolean, error: String?) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        when {
            error != null -> Text(error, style = AppTheme.typography.caption, color = AppTheme.colors.error)
            ready -> {
                AppIcon(AppIcons.Check, tint = AppTheme.colors.success, size = 16.dp)
                Text("카메라 사용 가능", style = AppTheme.typography.caption, color = AppTheme.colors.success)
                Text("· 비언어 피드백 포함", style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
            }
            else -> Text("카메라를 확인하는 중이에요.", style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
        }
    }
}

@PreviewTablet
@Composable
private fun InterviewSetupTabletPreview() {
    ChapssalddeokTheme(AppFormFactor.Tablet) { InterviewSetupTabletScreen(sampleSetupState, InterviewSetupActions()) }
}

@PreviewTablet
@Composable
private fun InterviewSetupTabletCameraErrorPreview() {
    ChapssalddeokTheme(AppFormFactor.Tablet) { InterviewSetupTabletScreen(cameraErrorSetupState, InterviewSetupActions()) }
}
