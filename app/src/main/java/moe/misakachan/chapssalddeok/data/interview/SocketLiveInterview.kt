package moe.misakachan.chapssalddeok.data.interview

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import moe.misakachan.chapssalddeok.data.error.appResult
import moe.misakachan.chapssalddeok.data.error.toAppError
import moe.misakachan.chapssalddeok.data.remote.ClientEvent
import moe.misakachan.chapssalddeok.data.remote.InterviewConnection
import moe.misakachan.chapssalddeok.domain.interview.InterviewEvent
import moe.misakachan.chapssalddeok.domain.interview.LiveInterview

/** [InterviewConnection]을 도메인 이벤트와 `Result`로 감싼다. */
class SocketLiveInterview(private val connection: InterviewConnection) : LiveInterview {
    override val events: Flow<InterviewEvent> = connection.events
        .map { it.toDomain() }
        .catch { emit(InterviewEvent.Failed(it.toAppError())) }

    override suspend fun sendAnswerStart(questionId: String) = appResult { connection.send(ClientEvent.AnswerStart(questionId)) }

    override suspend fun sendAnswerEnd(questionId: String, durationMs: Int?) =
        appResult { connection.send(ClientEvent.AnswerEnd(questionId, durationMs)) }

    override suspend fun sendAudio(pcm: ByteArray) = appResult { connection.sendAudio(pcm) }

    override suspend fun sendMetrics(questionId: String, posture: Double?, gazeFrontRatio: Double?) =
        appResult { connection.send(ClientEvent.Metrics(questionId, posture, gazeFrontRatio)) }

    override suspend fun finish() = appResult { connection.send(ClientEvent.Finish) }

    override suspend fun close() {
        runCatching { connection.close() }
    }
}
