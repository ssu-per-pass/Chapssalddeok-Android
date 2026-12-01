package moe.misakachan.chapssalddeok.presentation.interview

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.component.*
import moe.misakachan.chapssalddeok.ui.component.layout.AppNavDestination
import moe.misakachan.chapssalddeok.ui.preview.PreviewPhone
import moe.misakachan.chapssalddeok.ui.preview.PhonePreviewFrame
import moe.misakachan.chapssalddeok.ui.theme.*


@Composable
fun InterviewSetupPhoneScreen(state: InterviewSetupUiState, actions: InterviewSetupActions) {
    var environment by rememberSaveable { mutableStateOf(state.environment.cameraError != null || !state.environment.micDetected) }
    var options by rememberSaveable { mutableStateOf(false) }
    val hasConditions = state.selectedResume != null && state.jobRole.isNotBlank()
    BackHandler(environment) { environment = false }
    PhoneTaskScreen(
        title = if (environment) "환경 점검" else "면접 조건",
        onBack = { if (environment) environment = false else actions.onBack() },
        step = if (environment) 2 else 1,
        footer = {
            AppButton(
                if (environment) (if (state.starting) "면접을 만드는 중…" else "면접 시작하기") else "환경 점검으로",
                { if (environment) actions.onStart() else environment = true },
                enabled = hasConditions && (!environment || state.canStart),
            )
        },
    ) {
        Text(if (environment) "2/2 · ${state.length.minutes}분 · 기본 ${state.length.questions}문항" else "1/2 · 면접 조건",
            style = AppTheme.typography.bodyStrong, color = AppTheme.colors.textSecondary)
        if (environment) {
            Text(state.jobRole, style = AppTheme.typography.body, color = AppTheme.colors.textPrimary)
            SetupEnvironmentPanel(state, actions)
        } else {
            if (state.resumes.isEmpty()) {
                AppInfoBanner("면접에 사용할 이력서를 먼저 등록해 주세요.")
                AppButton("내 이력서로", { actions.onNavigate(AppNavDestination.Resume) }, variant = AppButtonVariant.Secondary)
            } else {
                AppDropdown(state.resumes.map { it.toDropdownOption() }, state.selectedResumeId,
                    { id -> state.resumes.firstOrNull { it.id == id }?.let(actions.onSelectResume) }, label = "사용할 이력서")
            }
            AppTextField(state.jobRole, actions.onJobRoleChange, label = "지원 직무")
            Text("진행 모드", style = AppTheme.typography.label)
            AppSegmentedTabs(listOf(AppTabOption(InterviewModeOption.PRACTICE, "연습 모드"), AppTabOption(InterviewModeOption.REAL, "실전 모드")), state.mode, actions.onModeChange)
            Text(if (state.mode == InterviewModeOption.PRACTICE) "질문 글자와 진행 시간을 표시해요." else "음성 중심으로 진행하며 시간을 숨겨요.", style = AppTheme.typography.bodySmall)
            Text("진행 시간", style = AppTheme.typography.label)
            AppOptionCardGroup(InterviewLength.entries.map { AppOptionCardOption(it, "${it.minutes}분", "${it.questions}문항") },
                state.length, actions.onLengthChange, columns = 3, compact = true)
            AppSwitchRow("꼬리질문", state.followUp, actions.onFollowUpChange, description = "기본 질문에 이어 추가 질문을 받아요.")
            AppButton(if (options) "추가 설정 접기" else "면접관 얼굴 설정", { options = !options }, variant = AppButtonVariant.Secondary)
            if (options) InterviewerOptions(state, actions)
        }
    }
}

@PreviewPhone
@Composable
private fun InterviewSetupPhonePreview() {
    ChapssalddeokTheme(AppFormFactor.Phone) { PhonePreviewFrame { InterviewSetupPhoneScreen(sampleSetupState, InterviewSetupActions()) } }
}

@PreviewPhone
@Composable
private fun InterviewSetupPhoneCameraErrorPreview() {
    ChapssalddeokTheme(AppFormFactor.Phone) { PhonePreviewFrame { InterviewSetupPhoneScreen(cameraErrorSetupState, InterviewSetupActions()) } }
}
