package moe.misakachan.chapssalddeok.presentation.interview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.component.*
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

@Composable
internal fun SetupEnvironmentPanel(state: InterviewSetupUiState, actions: InterviewSetupActions, modifier: Modifier = Modifier) {
    val env = state.environment
    val phone = AppTheme.formFactor == moe.misakachan.chapssalddeok.ui.theme.AppFormFactor.Phone
    AppCard(modifier, spacing = 14.dp) {
        AppCardHeader("면접 환경 점검", trailing = {
            AppBadge(if(!env.micDetected) "마이크 확인 필요" else if(state.media == InterviewMedia.VIDEO && env.cameraError != null) "카메라 확인 필요" else "준비 완료",
                tone = if(env.micDetected && (state.media == InterviewMedia.VOICE || env.cameraError == null)) AppTone.Success else AppTone.Primary)
        })
        if (phone) {
            Text("카메라 화면은 내 기기에서만 보이고 저장하거나 보내지 않아요.", style = AppTheme.typography.bodySmall, color = AppTheme.colors.textSecondary)
        }
        AppSegmentedTabs(listOf(AppTabOption(InterviewMedia.VIDEO, "영상 면접", AppIcons.Camera), AppTabOption(InterviewMedia.VOICE, "음성 면접", AppIcons.Mic)),
            state.media, actions.onMediaChange)
        if(state.media == InterviewMedia.VIDEO) {
            if(env.cameraError == null) SelfViewPreview(guide = true, message = "얼굴과 어깨가 화면에 보이도록 맞춰주세요")
            else Box(Modifier.fillMaxWidth().height(190.dp).background(AppTheme.colors.cameraBackground, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AppIcon(AppIcons.Camera, tint = AppTheme.colors.textOnPrimary)
                    Text("카메라 화면이 보이지 않아요", color = AppTheme.colors.textOnPrimary, style = AppTheme.typography.bodyStrong)
                    Text("카메라 연결과 렌즈 가림을 확인하고,\n카메라 사용을 허용해주세요.", color = AppTheme.colors.textOnPrimary, style = AppTheme.typography.caption)
                    AppButton("다시 확인", actions.onRetryEnvironment, variant = AppButtonVariant.Secondary, size = AppButtonSize.Small, fullWidth = false)
                }
            }
            if (!phone || env.cameraError != null) EnvironmentStatus(env.cameraReady, env.cameraError)
            if (env.cameraError != null) AppButton("음성으로 전환", { actions.onMediaChange(InterviewMedia.VOICE) }, variant = AppButtonVariant.Secondary)
        } else {
            Column(Modifier.fillMaxWidth().height(190.dp).background(AppTheme.colors.surfaceSoft, RoundedCornerShape(16.dp)),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                AppIcon(AppIcons.Mic, tint = AppTheme.colors.primary, size = 40.dp)
                Spacer(Modifier.height(16.dp))
                Text("목소리에 집중하는 면접", style = AppTheme.typography.bodyStrong, color = AppTheme.colors.textPrimary)
                Text("카메라 없이 목소리로 답변해요.\n마이크 입력과 녹음 소리를 확인해주세요.", style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
            }
            Text("✓ 카메라 사용 안 함 · 비언어 피드백 제외", style = AppTheme.typography.caption, color = AppTheme.colors.success)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppIcon(AppIcons.Mic, tint = AppTheme.colors.primary, size = 18.dp)
            Text("마이크 입력 확인", Modifier.weight(1f).padding(start = 8.dp), style = AppTheme.typography.bodyStrong, color = AppTheme.colors.textPrimary)
            Text(if(env.micDetected) "입력 감지됨" else "입력 감지 안 됨", style = AppTheme.typography.caption,
                color = if(env.micDetected) AppTheme.colors.success else AppTheme.colors.primary)
        }
        AppLevelMeter(env.micLevel)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(if (env.micDetected) "짧게 말한 뒤 소리를 확인해보세요." else "말해도 반응이 없다면 마이크를 확인해주세요.", Modifier.weight(1f),
                style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
            AppButton(if (!env.micDetected) "다시 확인" else "녹음 테스트", if(env.micDetected) actions.onTestRecording else actions.onRetryEnvironment,
                variant = AppButtonVariant.Secondary, size = AppButtonSize.Small, fullWidth = false)
        }
        state.error?.let { AppInfoBanner(it, tone = AppTone.Error) }
        AppInfoBanner(if(!env.micDetected) "마이크 입력이 감지되지 않았어요. 마이크 권한과 연결을 확인하고 다시 확인해 주세요."
            else if(env.cameraError != null && state.media == InterviewMedia.VIDEO) "카메라 사용이 어렵다면 음성 면접으로 진행할 수 있어요."
            else env.notice ?: "조용한 곳에서 마이크를 확인하고 시작해주세요.", tone = AppTone.Primary)
    }
}
