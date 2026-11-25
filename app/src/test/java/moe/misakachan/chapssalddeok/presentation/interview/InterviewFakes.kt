package moe.misakachan.chapssalddeok.presentation.interview

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.receiveAsFlow
import moe.misakachan.chapssalddeok.domain.error.AppError
import moe.misakachan.chapssalddeok.domain.interview.HistoryItem
import moe.misakachan.chapssalddeok.domain.interview.InterviewEvent
import moe.misakachan.chapssalddeok.domain.interview.InterviewMode
import moe.misakachan.chapssalddeok.domain.interview.InterviewOptions
import moe.misakachan.chapssalddeok.domain.interview.InterviewRepository
import moe.misakachan.chapssalddeok.domain.interview.InterviewSession
import moe.misakachan.chapssalddeok.domain.interview.LiveInterview
import moe.misakachan.chapssalddeok.domain.interview.SessionStatus
import moe.misakachan.chapssalddeok.domain.user.ProfileUpdate
import moe.misakachan.chapssalddeok.domain.user.UserProfile
import moe.misakachan.chapssalddeok.domain.user.UserRepository

/** 이벤트를 [channel]로 밀어 넣고, 보낸 메시지를 [sent]에 문자열로 남기는 가짜 연결. */
class FakeLive : LiveInterview {
    val channel = Channel<InterviewEvent>(Channel.UNLIMITED)
    override val events: Flow<InterviewEvent> = channel.receiveAsFlow()
    val sent = mutableListOf<String>()
    val audio = mutableListOf<ByteArray>()
    var finished = false
    var closed = false

    fun emit(event: InterviewEvent) {
        channel.trySend(event)
    }

    override suspend fun sendAnswerStart(questionId: String): Result<Unit> = Result.success(Unit).also { sent += "start:$questionId" }
    override suspend fun sendAnswerEnd(questionId: String, durationMs: Int?): Result<Unit> =
        Result.success(Unit).also { sent += "end:$questionId:$durationMs" }

    override suspend fun sendAudio(pcm: ByteArray): Result<Unit> = Result.success(Unit).also { audio += pcm }
    override suspend fun sendMetrics(questionId: String, posture: Double?, gazeFrontRatio: Double?): Result<Unit> = Result.success(Unit)
    override suspend fun finish(): Result<Unit> = Result.success(Unit).also { finished = true }
    override suspend fun close() {
        closed = true
    }
}

/** [connect]는 [lives]를 차례로 돌려주고, 다 쓰면 [exhausted]로 실패한다. */
class FakeInterviews(
    val lives: MutableList<FakeLive> = mutableListOf(),
    var created: Result<InterviewSession> = Result.success(InterviewSession("sess", SessionStatus.CREATED, "r1", "백엔드", InterviewMode.MOCK, true)),
    var exhausted: AppError = AppError.network(),
) : InterviewRepository {
    var lastOptions: InterviewOptions? = null
    var connects = 0

    override suspend fun create(options: InterviewOptions): Result<InterviewSession> {
        lastOptions = options
        return created
    }

    override suspend fun get(id: String): Result<InterviewSession> = error("unused")
    override suspend fun history(limit: Int): Result<List<HistoryItem>> = error("unused")
    override suspend fun connect(sessionId: String): Result<LiveInterview> {
        connects++
        return if (lives.isEmpty()) Result.failure(exhausted) else Result.success(lives.removeAt(0))
    }
}

class FakeSpeaker(var autoFinish: Boolean = true) : Speaker {
    val spoken = mutableListOf<String>()
    var gate = CompletableDeferred<Unit>()
    var shutdownCalled = false

    override suspend fun speak(text: String): Boolean {
        spoken += text
        if (!autoFinish) gate.await()
        return true
    }

    override fun stop() = Unit
    override fun shutdown() {
        shutdownCalled = true
    }
}

/** [chunks]를 한 번 넘기고 취소될 때까지 대기한다. [failure]가 있으면 바로 던진다. */
class FakeRecorder(
    var chunks: List<ByteArray> = listOf(ByteArray(8)),
    var failure: Exception? = null,
    var levelValues: List<Float> = listOf(0.4f),
    var levelsFailure: Exception? = null,
) : AudioRecorder {
    var recording = false
    var starts = 0

    override suspend fun record(chunkBytes: Int, onChunk: suspend (ByteArray) -> Unit) {
        failure?.let { throw it }
        starts++
        recording = true
        try {
            chunks.forEach { onChunk(it) }
            awaitCancellation()
        } finally {
            recording = false
        }
    }

    override fun levels(): Flow<Float> = flow {
        levelsFailure?.let { throw it }
        levelValues.forEach { emit(it) }
    }
}

class FakeUsers(job: String? = null) : UserRepository {
    override val profile = MutableStateFlow<UserProfile?>(UserProfile("u1", "a@b.com", "민지", job, null, null))
    override suspend fun me(): Result<UserProfile> = Result.success(profile.value!!)
    override suspend fun updateProfile(update: ProfileUpdate): Result<UserProfile> = me()
}
