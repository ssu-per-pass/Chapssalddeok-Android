package moe.misakachan.chapssalddeok.domain.interview

import kotlinx.coroutines.flow.Flow
import moe.misakachan.chapssalddeok.domain.error.AppError

/** 면접 WebSocket에서 오는 이벤트. */
sealed interface InterviewEvent {
    /** 면접관 질문. 꼬리질문은 [depth]가 1~2이고 [number]는 기본 질문 번호와 같다. */
    data class Question(val questionId: String, val seq: Int, val depth: Int, val number: Int, val total: Int, val text: String, val lead: String? = null) : InterviewEvent

    /** 꼬리질문 준비가 길어질 때 면접관이 하는 말. */
    data class Filler(val text: String) : InterviewEvent

    /** 답변 음성 인식 결과. */
    data class Transcript(val questionId: String, val text: String) : InterviewEvent

    /** 한도·장애로 꼬리질문을 생략하고 진행한다. */
    data class Degraded(val reason: String) : InterviewEvent

    data object Finished : InterviewEvent

    /** 서버가 보낸 오류나 연결 끊김. [error]의 메시지는 한국어 안내다. */
    data class Failed(val error: AppError) : InterviewEvent
}

/**
 * 진행 중인 면접 연결. 보내기 함수는 `Result`로 실패를 알린다.
 * [events]는 예외를 던지지 않는다: 연결이 비정상으로 끊기면 [InterviewEvent.Failed]를 내고 끝난다.
 */
interface LiveInterview {
    val events: Flow<InterviewEvent>

    suspend fun sendAnswerStart(questionId: String): Result<Unit>

    suspend fun sendAnswerEnd(questionId: String, durationMs: Int? = null): Result<Unit>

    /** 16kHz·모노·16bit PCM 조각(약 20~40KB씩). */
    suspend fun sendAudio(pcm: ByteArray): Result<Unit>

    /** 기기에서 계산한 지표(0.0~1.0 비율). */
    suspend fun sendMetrics(questionId: String, posture: Double?, gazeFrontRatio: Double?): Result<Unit>

    /** 면접을 일찍 끝낸다. */
    suspend fun finish(): Result<Unit>

    suspend fun close()
}
