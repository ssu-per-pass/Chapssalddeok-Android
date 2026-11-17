package moe.misakachan.chapssalddeok.presentation.interview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import moe.misakachan.chapssalddeok.ui.component.layout.PhoneNavigationShell
import moe.misakachan.chapssalddeok.ui.preview.PreviewPhone
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

private val modeOptions = listOf(
    AppOptionCardOption(InterviewModeOption.REAL, "실전 모드", "음성 질문만 · 시간 표시 없음"),
    AppOptionCardOption(InterviewModeOption.PRACTICE, "연습 모드", "음성 + 글씨 질문 · 일시정지 가능"),
)

private val lengthOptions = InterviewLength.entries.map {
    AppOptionCardOption(it, "${it.minutes}분", "${it.questions}문항")
}

/**
 * 폰 면접 설정: 모드, 조건, 환경 점검을 세로로 쌓고 시작 버튼은 맨 아래에 둔다.
 * 폰용 시안이 아직 없어서 태블릿 시안을 1열로 재배치한 임시 구성이다.
 */
@Composable
fun InterviewSetupPhoneScreen(state: InterviewSetupUiState, actions: InterviewSetupActions) {
    PhoneNavigationShell(selected = AppNavDestination.Interview, onSelect = actions.onNavigate) {
        AppPage {
            AppPageHeader(
                title = "나에게 맞는 면접을\n준비해볼까요?",
                eyebrow = "INTERVIEW SETUP",
                subtitle = "조건을 고르고 카메라와 마이크를 확인해요.",
            )
            Text("진행 모드", style = AppTheme.typography.label, color = AppTheme.colors.textPrimary)
            AppOptionCardGroup(modeOptions, state.mode, actions.onModeChange, columns = 1)
            AppCard(spacing = 16.dp) {
                AppCardHeader("면접 조건", trailing = { AppBadge("이력서 맞춤 질문") })
                AppDropdown(
                    options = state.resumes.map { it.toDropdownOption() },
                    selected = state.selectedResumeId,
                    onSelected = { id -> state.resumes.firstOrNull { it.id == id }?.let(actions.onSelectResume) },
                    label = "사용할 이력서",
                )
                AppTextField(state.jobRole, actions.onJobRoleChange, label = "지원 직무", placeholder = "예: 안드로이드 개발", style = AppFieldStyle.Filled)
                Text("진행 시간", style = AppTheme.typography.label, color = AppTheme.colors.textPrimary)
                AppOptionCardGroup(lengthOptions, state.length, actions.onLengthChange, columns = 3)
                AppSwitchRow(
                    "꼬리질문으로 더 깊게 연습하기", state.followUp, actions.onFollowUpChange,
                    description = "답변에 따라 최대 2단계까지 이어져요.",
                )
            }
            AppCard(spacing = 14.dp) {
                AppCardHeader("면접 환경 점검", trailing = {
                    if (state.environment.cameraError == null && state.environment.cameraReady) AppBadge("준비 완료", tone = AppTone.Success)
                })
                AppSegmentedTabs(
                    listOf(AppTabOption(InterviewMedia.VIDEO, "영상 면접", AppIcons.Camera), AppTabOption(InterviewMedia.VOICE, "음성 면접", AppIcons.Mic)),
                    state.media, actions.onMediaChange,
                )
                if (state.media == InterviewMedia.VIDEO) {
                    AppCameraPreview(guide = true, message = state.environment.cameraError ?: "얼굴과 어깨가 보이도록 맞춰주세요")
                    EnvironmentStatus(state.environment.cameraReady, state.environment.cameraError)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppIcon(AppIcons.Mic, tint = AppTheme.colors.primary, size = 20.dp)
                    Text("마이크 입력 확인", Modifier.weight(1f), style = AppTheme.typography.bodyStrong, color = AppTheme.colors.textPrimary)
                    if (state.environment.micDetected) Text("입력 감지됨", style = AppTheme.typography.caption, color = AppTheme.colors.success)
                }
                AppLevelMeter(state.environment.micLevel)
                AppButton("녹음 테스트", actions.onTestRecording, variant = AppButtonVariant.Secondary, size = AppButtonSize.Small)
                state.environment.notice?.let { AppInfoBanner(it, tone = AppTone.Primary) }
            }
            val media = if (state.media == InterviewMedia.VIDEO) "영상 면접" else "음성 면접"
            Text("$media · 기본 질문 ${state.length.questions}개 · 약 ${state.length.minutes}분", style = AppTheme.typography.bodyStrong, color = AppTheme.colors.textPrimary)
            AppButton("면접 시작하기", actions.onStart, enabled = state.canStart)
            AppButton("홈으로", actions.onHome, Modifier.fillMaxWidth(), variant = AppButtonVariant.Secondary)
        }
    }
}

@PreviewPhone
@Composable
private fun InterviewSetupPhonePreview() {
    ChapssalddeokTheme(AppFormFactor.Phone) { InterviewSetupPhoneScreen(sampleSetupState, InterviewSetupActions()) }
}

@PreviewPhone
@Composable
private fun InterviewSetupPhoneCameraErrorPreview() {
    ChapssalddeokTheme(AppFormFactor.Phone) { InterviewSetupPhoneScreen(cameraErrorSetupState, InterviewSetupActions()) }
}
