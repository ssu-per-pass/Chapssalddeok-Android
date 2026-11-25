package moe.misakachan.chapssalddeok.presentation.interview

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.R
import moe.misakachan.chapssalddeok.ui.component.*
import moe.misakachan.chapssalddeok.ui.theme.*

/** The immersive video alternative in Figma I01/I02, sharing the same session actions. */
@Composable
fun ImmersiveInterviewScreen(state: InterviewRoomUiState, actions: InterviewRoomActions) {
    val tablet = AppTheme.formFactor == AppFormFactor.Tablet
    if (!tablet) {
        InterviewRoomPhoneScreen(state, actions)
        return
    }
    val practice = state.modeLabel != "실전 모드"
    BoxWithConstraints(Modifier.fillMaxSize().background(AppTheme.colors.primaryTint).safeDrawingPadding()) {
        Column(Modifier.align(Alignment.TopStart).padding(if(tablet) 48.dp else 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(Modifier.size(40.dp).background(AppTheme.colors.primary, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                    AppIcon(AppIcons.Mic, tint = AppTheme.colors.textOnPrimary)
                }
                Column {
                    Text("AI 면접관", style = AppTheme.typography.bodyStrong, color = AppTheme.colors.textPrimary)
                    Text(state.modeLabel + if(state.phase == RoomPhase.LISTENING) " · 답변 녹음 중" else "", style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
                }
            }
            if(state.phase != RoomPhase.FINISHED) AppButton("면접 종료", actions.onFinish, variant = AppButtonVariant.Text, fullWidth = false)
        }
        if(state.cameraOn) AppCameraPreview(Modifier.align(Alignment.TopEnd).padding(top = 36.dp, end = if(tablet) 48.dp else 12.dp)
            .width(if(tablet) 264.dp else 104.dp))
        Box(Modifier.align(Alignment.TopCenter).padding(top = if(tablet) 36.dp else 140.dp)
            .width(if(tablet) 620.dp else 260.dp).height(maxHeight * if(tablet) .72f else .43f), contentAlignment = Alignment.Center) {
            when(state.interviewerFace) {
                "웃는 찹쌀떡" -> AppMascot(MascotFace.SmileSoft, width = if(tablet) 300.dp else 160.dp)
                "차분한 찹쌀떡" -> AppMascot(MascotFace.Calm, width = if(tablet) 300.dp else 160.dp)
                else -> AppIllustration(R.drawable.figma_interviewer, Modifier.fillMaxSize())
            }
        }
        Column(Modifier.align(Alignment.BottomCenter).padding(horizontal = if(tablet) 72.dp else 20.dp, vertical = 24.dp)
            .fillMaxWidth().background(AppTheme.colors.surface, RoundedCornerShape(24.dp)).padding(if(tablet) 32.dp else 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
            if(practice && state.phase != RoomPhase.FINISHED) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("질문 %02d · ${state.category ?: "프로젝트 경험"}".format(state.number), style = AppTheme.typography.caption, color = AppTheme.colors.primary)
                    Text(if(state.phase == RoomPhase.LISTENING) "답변 녹음 시간  ${state.answerElapsedText}" else "면접 진행 시간  ${state.elapsedText.orEmpty()}",
                        style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
                }
                Text(state.question, style = AppTheme.typography.question, color = AppTheme.colors.textPrimary,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
            when(state.phase) {
                RoomPhase.READY, RoomPhase.LISTENING -> {
                    val recording = state.phase == RoomPhase.LISTENING
                    Box(Modifier.size(56.dp).background(AppTheme.colors.primary, CircleShape)
                        .semantics { contentDescription = if(recording) "답변 완료" else "답변 시작" }
                        .clickable(onClick = if(recording) actions.onEndAnswer else actions.onStartAnswer), contentAlignment = Alignment.Center) {
                        if(recording) Box(Modifier.size(18.dp).background(AppTheme.colors.surface, RoundedCornerShape(3.dp)))
                        else AppIcon(AppIcons.Mic, tint = AppTheme.colors.textOnPrimary)
                    }
                }
                RoomPhase.ASKING -> AppButton("질문 듣는 중", {}, enabled = false, fullWidth = false)
                RoomPhase.PROCESSING -> AppWaveform()
                RoomPhase.FINISHED -> AppButton("리포트 보기", actions.onViewReport, fullWidth = false)
            }
            Text(when(state.phase) {
                RoomPhase.READY -> "준비되면 버튼을 눌러주세요. 누르는 순간 답변 녹음이 시작돼요."
                RoomPhase.LISTENING -> "답변을 녹음하고 있어요. 멈추고 싶으면 정지 버튼을 눌러주세요."
                RoomPhase.ASKING -> "질문이 끝나면 답변을 시작할 수 있어요."
                RoomPhase.PROCESSING -> "다음 질문을 준비하고 있어요."
                RoomPhase.FINISHED -> "수고하셨어요. 리포트에서 결과를 확인해보세요."
            }, style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
        }
    }
}
