package moe.misakachan.chapssalddeok.presentation.interview

import androidx.compose.runtime.Composable
import moe.misakachan.chapssalddeok.ui.component.AppButtonVariant
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

/**
 * 면접 진행 단계.
 * ASKING=면접관이 질문을 읽는 중, READY=답변을 시작할 수 있음, LISTENING=답변 녹음 중,
 * PROCESSING=답변 인식·꼬리질문 준비 중, FINISHED=면접 끝.
 */
enum class RoomPhase { ASKING, READY, LISTENING, PROCESSING, FINISHED }

/** 서버 `question`/`transcript`/`filler` 이벤트를 화면 상태로 옮긴 모양. [notice]는 조작 줄의 설명 자리에 보인다. */
data class InterviewRoomUiState(
    val number: Int = 1,
    val total: Int = 5,
    val question: String = "",
    val transcript: String? = null,
    val phase: RoomPhase = RoomPhase.ASKING,
    val notice: String? = null,
    val category: String? = null,
    val hint: String? = null,
    val modeLabel: String = "연습 모드",
    val jobRole: String = "",
    /** 연습 모드에서만 값이 있다(실전 모드는 시간을 보여주지 않는다). */
    val elapsedText: String? = null,
    val answerElapsedText: String = "00:00",
    val pausable: Boolean = true,
    val cameraOn: Boolean = true,
    val immersive: Boolean = false,
    val interviewerFace: String = "기본 면접관",
    val endedEarly: Boolean = false,
    /** 전화면접: 버튼 없이 질문 뒤 바로 듣고, 말이 끝나면 자동으로 넘어간다. */
    val phoneCall: Boolean = false,
    /** 답변이 하나라도 인식됐는지. 없으면 리포트를 만들 수 없다. */
    val hasAnswer: Boolean = false,
    /** 이어갈 수 없는 오류(한국어). 값이 있으면 면접방 대신 오류 화면을 보인다. */
    val error: String? = null,
    val errorRetryable: Boolean = false,
)

data class InterviewRoomActions(
    val onStartAnswer: () -> Unit = {},
    val onEndAnswer: () -> Unit = {},
    val onReplay: () -> Unit = {},
    val onPause: () -> Unit = {},
    val onFinish: () -> Unit = {},
    val onViewReport: () -> Unit = {},
)

/** 화면 종류에 맞는 면접 진행 화면을 고른다. 태블릿·폰은 파일이 따로이고 같은 상태와 동작을 받는다. */
@Composable
fun InterviewRoomScreen(state: InterviewRoomUiState, actions: InterviewRoomActions = InterviewRoomActions()) {
    if (state.immersive) { ImmersiveInterviewScreen(state, actions); return }
    when (AppTheme.formFactor) {
        AppFormFactor.Tablet -> InterviewRoomTabletScreen(state, actions)
        AppFormFactor.Phone -> InterviewRoomPhoneScreen(state, actions)
    }
}

/** 하단 조작 줄에 보여줄 내용. 단계마다 상태 글, 버튼 글, 활성 여부가 정해진다. */
internal data class RoomControl(
    val title: String,
    val description: String?,
    val recording: Boolean = false,
    val secondary: String? = null,
    val primary: String? = null,
    val primaryEnabled: Boolean = true,
    val primaryVariant: AppButtonVariant = AppButtonVariant.Primary,
)

internal fun InterviewRoomUiState.control(): RoomControl = baseControl().let { if (notice != null) it.copy(description = notice) else it }

private fun InterviewRoomUiState.baseControl(): RoomControl = if (phoneCall) phoneControl() else when (phase) {
    RoomPhase.ASKING -> RoomControl("질문을 듣고 있어요", "질문 재생 중에는 답변을 녹음하지 않아요.", primary = "질문 재생 중", primaryEnabled = false)
    RoomPhase.READY -> RoomControl("준비되면 답변을 시작해주세요", "아직 답변은 녹음되지 않아요.", primary = "답변 시작")
    RoomPhase.LISTENING -> RoomControl(
        "답변 녹음 중  $answerElapsedText", "말을 마쳤다면 답변 완료를 눌러주세요.", recording = true,
        secondary = if (pausable) "일시정지" else null, primary = "답변 완료",
    )
    RoomPhase.PROCESSING -> RoomControl("녹음을 마치고 답변을 전송하고 있어요", "다음 질문을 준비하는 동안 잠시만 기다려주세요.", primary = "다음 질문 준비 중", primaryEnabled = false)
    RoomPhase.FINISHED -> finishedControl()
}

/** 전화면접: 버튼 없이 면접관이 묻고 → 바로 듣고 → 말이 끝나면 넘어간다. 마이크 권한이 없을 때만 답변 시작 버튼이 남는다. */
private fun InterviewRoomUiState.phoneControl(): RoomControl = when (phase) {
    RoomPhase.ASKING -> RoomControl("면접관이 말하고 있어요", "질문이 끝나면 바로 대답하시면 돼요.")
    RoomPhase.READY -> RoomControl("말씀해 주세요", "마이크를 허용하면 질문이 끝나자마자 바로 듣기 시작해요.", primary = "답변 시작")
    RoomPhase.LISTENING -> RoomControl(
        "듣고 있어요  $answerElapsedText", "말을 마치면 알아서 다음으로 넘어가요.", recording = true, primary = "답변 완료",
    )
    RoomPhase.PROCESSING -> RoomControl("잘 들었습니다", "잠시만 기다려 주세요.")
    RoomPhase.FINISHED -> finishedControl()
}

/** 답이 하나도 없으면 리포트를 만들 수 없어서 홈으로 보낸다. */
private fun InterviewRoomUiState.finishedControl(): RoomControl =
    if (hasAnswer) RoomControl("면접이 끝났어요", "수고하셨어요. 리포트에서 결과를 확인해보세요.", primary = "리포트 보기")
    else RoomControl("면접이 끝났어요", "답변한 내용이 없어 리포트는 만들지 않았어요.", primary = "홈으로")

internal fun InterviewRoomUiState.speakerLabel(): String? = when (phase) {
    RoomPhase.ASKING -> "AI 면접관이 질문하고 있어요"
    RoomPhase.PROCESSING -> "AI 면접관이 다음 질문을 준비해요"
    else -> "AI 면접관"
}

// 프리뷰·디버그(FigmaStates) 전용 예시 데이터. 운영 경로에서는 쓰지 않는다.
internal val sampleRoomAsking = InterviewRoomUiState(
    number = 2, total = 5, question = "앱 개발 과정에서 가장 어려웠던 문제는\n무엇이고, 어떻게 해결했나요?",
    phase = RoomPhase.ASKING, category = "프로젝트 경험", hint = "내 이력서의 '면접 리허설' 프로젝트 기반 질문",
    jobRole = "안드로이드 개발", elapsedText = "05:00",
)
internal val sampleRoomListening = sampleRoomAsking.copy(phase = RoomPhase.LISTENING, answerElapsedText = "01:24", elapsedText = "06:30", transcript = "음 그러니까 저는…")
internal val sampleRoomProcessing = sampleRoomAsking.copy(phase = RoomPhase.PROCESSING, notice = "답변을 분석하는 중이에요.")
