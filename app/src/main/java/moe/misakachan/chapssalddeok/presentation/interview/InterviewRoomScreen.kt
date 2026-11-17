package moe.misakachan.chapssalddeok.presentation.interview

import androidx.compose.runtime.Composable
import moe.misakachan.chapssalddeok.ui.component.AppButton
import moe.misakachan.chapssalddeok.ui.component.AppCard
import moe.misakachan.chapssalddeok.ui.component.AppScaffold
import moe.misakachan.chapssalddeok.ui.component.AppSecondaryButton
import moe.misakachan.chapssalddeok.ui.component.BodyText
import moe.misakachan.chapssalddeok.ui.component.SectionTitle
import moe.misakachan.chapssalddeok.ui.preview.TabletPhonePreview
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

enum class RoomPhase { ASKING, LISTENING, PROCESSING, FINISHED }

/** 서버 `question`/`transcript`/`filler` 이벤트를 화면 상태로 옮긴 모양. 카메라 미리보기는 연동 단계에서 이 위에 얹는다. */
data class InterviewRoomUiState(
    val number: Int = 1,
    val total: Int = 5,
    val question: String = "",
    val transcript: String? = null,
    val phase: RoomPhase = RoomPhase.ASKING,
    val notice: String? = null,
)

@Composable
fun InterviewRoomScreen(
    state: InterviewRoomUiState,
    onStartAnswer: () -> Unit,
    onEndAnswer: () -> Unit,
    onFinish: () -> Unit,
    onViewReport: () -> Unit,
) {
    AppScaffold(title = "면접 ${state.number}/${state.total}") {
        SectionTitle("면접관")
        AppCard { BodyText(state.question) }
        state.notice?.let { BodyText(it) }
        state.transcript?.let {
            SectionTitle("내 답변")
            AppCard { BodyText(it) }
        }
        when (state.phase) {
            RoomPhase.ASKING -> AppButton("답변 시작", onStartAnswer)
            RoomPhase.LISTENING -> AppButton("답변 끝내기", onEndAnswer)
            RoomPhase.PROCESSING -> BodyText("답변을 분석하는 중입니다…")
            RoomPhase.FINISHED -> AppButton("리포트 보기", onViewReport)
        }
        if (state.phase != RoomPhase.FINISHED) AppSecondaryButton("면접 끝내기", onFinish)
    }
}

@TabletPhonePreview
@Composable
private fun InterviewRoomPreview() {
    ChapssalddeokTheme {
        InterviewRoomScreen(
            InterviewRoomUiState(2, 5, "프로젝트에서 가장 어려웠던 점은 무엇인가요?", "음 그러니까 저는…", RoomPhase.LISTENING),
            {}, {}, {}, {},
        )
    }
}
