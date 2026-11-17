package moe.misakachan.chapssalddeok.presentation.interview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import moe.misakachan.chapssalddeok.ui.preview.PreviewPhone
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

/**
 * 폰 면접 진행: 상태 줄, 질문 무대, 내 화면(작게, 가운데), 조작 줄을 세로로 쌓는다. 내비게이션 바는 없다.
 * 폰용 시안이 아직 없어서 태블릿 시안을 1열로 재배치한 임시 구성이다.
 */
@Composable
fun InterviewRoomPhoneScreen(state: InterviewRoomUiState, actions: InterviewRoomActions) {
    val control = state.control()
    Column(
        Modifier.fillMaxSize().background(AppTheme.colors.background).safeDrawingPadding().padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        AppInterviewTopBar(
            title = state.modeLabel,
            subtitle = "${state.jobRole} · 질문 %02d / %02d".format(state.number, state.total),
            timerText = state.elapsedText,
            onExit = actions.onFinish.takeIf { state.phase != RoomPhase.FINISHED },
        )
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
        ) {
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
            if (state.cameraOn) {
                AppCameraPreview(Modifier.width(200.dp), label = "내 화면", status = "카메라 켜짐")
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

@PreviewPhone
@Composable
private fun InterviewRoomPhoneAskingPreview() {
    ChapssalddeokTheme(AppFormFactor.Phone) { InterviewRoomPhoneScreen(sampleRoomAsking, InterviewRoomActions()) }
}

@PreviewPhone
@Composable
private fun InterviewRoomPhoneListeningPreview() {
    ChapssalddeokTheme(AppFormFactor.Phone) { InterviewRoomPhoneScreen(sampleRoomListening, InterviewRoomActions()) }
}

@PreviewPhone
@Composable
private fun InterviewRoomPhoneProcessingPreview() {
    ChapssalddeokTheme(AppFormFactor.Phone) { InterviewRoomPhoneScreen(sampleRoomProcessing, InterviewRoomActions()) }
}
