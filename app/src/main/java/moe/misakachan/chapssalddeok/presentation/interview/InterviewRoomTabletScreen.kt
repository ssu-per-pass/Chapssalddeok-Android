package moe.misakachan.chapssalddeok.presentation.interview

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.component.AppCameraPreview
import moe.misakachan.chapssalddeok.ui.component.AppInterviewControlBar
import moe.misakachan.chapssalddeok.ui.component.AppInterviewTopBar
import moe.misakachan.chapssalddeok.ui.component.AppProgressDots
import moe.misakachan.chapssalddeok.ui.component.AppQuestionStage
import moe.misakachan.chapssalddeok.ui.component.AppQuoteBox
import moe.misakachan.chapssalddeok.ui.component.AppWaveform
import moe.misakachan.chapssalddeok.ui.preview.PreviewTablet
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

/** 태블릿·폴더블 면접 진행: 위 상태 줄, 가운데 질문 무대와 내 화면(오른쪽), 아래 조작 줄. 디자인 `I01~I04`를 따른다. */
@Composable
fun InterviewRoomTabletScreen(state: InterviewRoomUiState, actions: InterviewRoomActions) {
    val colors = AppTheme.colors
    val control = state.control()
    Column(
        Modifier.fillMaxSize().background(colors.background).safeDrawingPadding().padding(horizontal = 48.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        AppInterviewTopBar(
            title = "${state.modeLabel} · ${state.jobRole}",
            subtitle = "기본 질문 %02d / %02d".format(state.number, state.total),
            timerText = state.elapsedText,
            onExit = actions.onFinish.takeIf { state.phase != RoomPhase.FINISHED },
        )
        Row(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(colors.surface, RoundedCornerShape(AppTheme.dimens.cardRadius))
                .border(1.dp, colors.border, RoundedCornerShape(AppTheme.dimens.cardRadius))
                .padding(32.dp),
            horizontalArrangement = Arrangement.spacedBy(32.dp),
        ) {
            Column(Modifier.weight(1f).fillMaxSize(), verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically)) {
                AppQuestionStage(
                    question = state.question,
                    speaker = state.speakerLabel(),
                    category = state.category,
                    hint = state.hint,
                    indicator = {
                        when (state.phase) {
                            RoomPhase.ASKING -> AppWaveform()
                            RoomPhase.READY -> moe.misakachan.chapssalddeok.ui.component.AppButton("질문 다시 듣기", actions.onReplay, variant = moe.misakachan.chapssalddeok.ui.component.AppButtonVariant.Text, fullWidth = false)
                            RoomPhase.LISTENING -> AppProgressDots(10, 3)
                            else -> AppProgressDots(10, 3)
                        }
                    },
                )
                state.transcript?.let { AppQuoteBox(it, label = "내 답변") }
            }
            if (state.cameraOn) {
                Box(Modifier.width(264.dp)) { AppCameraPreview(label = "내 화면", status = "카메라 켜짐") }
            }
        }
        AppInterviewControlBar(
            statusTitle = control.title,
            statusDescription = control.description,
            recording = control.recording,
            secondaryLabel = control.secondary,
            onSecondary = actions.onPause,
            primaryLabel = control.primary,
            onPrimary = {
                when (state.phase) {
                    RoomPhase.READY -> actions.onStartAnswer()
                    RoomPhase.LISTENING -> actions.onEndAnswer()
                    RoomPhase.FINISHED -> actions.onViewReport()
                    else -> Unit
                }
            },
            primaryEnabled = control.primaryEnabled,
        )
    }
}

@PreviewTablet
@Composable
private fun InterviewRoomTabletAskingPreview() {
    ChapssalddeokTheme(AppFormFactor.Tablet) { InterviewRoomTabletScreen(sampleRoomAsking, InterviewRoomActions()) }
}

@PreviewTablet
@Composable
private fun InterviewRoomTabletReadyPreview() {
    ChapssalddeokTheme(AppFormFactor.Tablet) { InterviewRoomTabletScreen(sampleRoomAsking.copy(phase = RoomPhase.READY), InterviewRoomActions()) }
}

@PreviewTablet
@Composable
private fun InterviewRoomTabletListeningPreview() {
    ChapssalddeokTheme(AppFormFactor.Tablet) { InterviewRoomTabletScreen(sampleRoomListening, InterviewRoomActions()) }
}

@PreviewTablet
@Composable
private fun InterviewRoomTabletProcessingPreview() {
    ChapssalddeokTheme(AppFormFactor.Tablet) { InterviewRoomTabletScreen(sampleRoomProcessing, InterviewRoomActions()) }
}
