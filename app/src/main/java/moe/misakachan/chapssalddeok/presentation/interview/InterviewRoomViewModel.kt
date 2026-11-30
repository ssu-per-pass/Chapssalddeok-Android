package moe.misakachan.chapssalddeok.presentation.interview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import moe.misakachan.chapssalddeok.domain.error.AppError
import moe.misakachan.chapssalddeok.domain.interview.InterviewEvent
import moe.misakachan.chapssalddeok.domain.interview.InterviewRepository
import moe.misakachan.chapssalddeok.domain.interview.LiveInterview

/**
 * 면접방. 서버 이벤트(질문·전사·꼬리질문 멘트·종료·오류)를 [InterviewRoomUiState]로 옮기고,
 * 답변 녹음을 PCM 조각으로 서버에 보낸다.
 *
 * 단계: 질문이 오면 ASKING(질문 읽는 중) → 다 읽으면 READY → 답변 시작하면 LISTENING(녹음·전송) →
 * 답변 완료(또는 120초)면 PROCESSING(서버가 인식·다음 질문 준비) → 다음 질문은 다시 ASKING, 마지막은 FINISHED.
 * 연결이 끊기면 한 번 다시 연결해 이어 가고, 그래도 안 되면 [InterviewRoomUiState.error]를 낸다.
 */
class InterviewRoomViewModel(
    private val sessionId: String,
    private val interviews: InterviewRepository,
    private val speaker: Speaker,
    private val recorder: AudioRecorder,
    configs: InterviewLaunchConfigs,
    /** 답변 길이를 재는 시계(밀리초). 테스트에서 가상 시간으로 바꾼다. */
    private val clockMs: () -> Long = { System.nanoTime() / 1_000_000 },
    /** 화면을 떠난 뒤에도 소켓을 닫을 때 쓰는 범위. */
    private val appScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
) : ViewModel() {
    private val config = configs.get(sessionId) ?: RoomLaunchConfig()

    private val _uiState = MutableStateFlow(
        InterviewRoomUiState(
            phase = RoomPhase.PROCESSING,
            notice = CONNECTING,
            modeLabel = if (config.practice) "연습 모드" else "실전 모드",
            jobRole = config.jobRole,
            elapsedText = if (config.practice) "00:00" else null,
            pausable = config.practice,
            cameraOn = config.video,
            immersive = config.immersive,
            interviewerFace = config.face,
            phoneCall = config.phoneCall,
        ),
    )
    val uiState: StateFlow<InterviewRoomUiState> = _uiState.asStateFlow()

    private var live: LiveInterview? = null
    private var generation = 0
    private var listenJob: Job? = null
    private var speechJob: Job? = null
    private var recordJob: Job? = null
    private var stopJob: Job? = null
    private var tickJob: Job? = null

    private var questionId: String? = null
    private var terminal = false
    private var reconnectUsed = false

    /** 일시정지로 멈춘 답변이 서버에 열려 있다(answer.start는 이미 보냈다). */
    private var answerPaused = false
    private var answerAccumMs = 0L
    private var segmentStartMs = 0L
    private var swallowEmpty = false
    private var elapsedSeconds = 0

    /** 마이크 권한이 있어야 전화면접이 자동으로 듣기 시작한다. 화면이 권한을 확인한 뒤 알려 준다. */
    private var micAllowed = false

    // 전화면접의 말 끝 감지(조각마다 소리 크기를 본다).
    private var speechChunks = 0
    private var silentChunks = 0
    private var totalChunks = 0
    private var endingByVoice = false

    init {
        connect()
        startTicker()
    }

    // ---- 연결 ----

    private fun connect() {
        val gen = ++generation
        listenJob?.cancel()
        val previous = live
        live = null
        listenJob = viewModelScope.launch {
            previous?.let { old -> appScope.launch { runCatching { old.close() } } }
            interviews.connect(sessionId).fold(
                onSuccess = { next ->
                    live = next
                    next.events.collect { if (gen == generation) handle(it) }
                    // 이벤트가 끝났는데 종료·오류로 닫힌 게 아니면 연결이 끊긴 것이다.
                    if (gen == generation && !terminal) onConnectionLost(null)
                },
                onFailure = { if (gen == generation) fail(it.asAppError()) },
            )
        }
    }

    private fun onConnectionLost(error: AppError?) {
        if (terminal) return
        if (reconnectUsed) {
            fail(error ?: AppError.network())
            return
        }
        reconnectUsed = true
        stopRecordingAsync()
        speechJob?.cancel()
        speaker.stop()
        answerPaused = false
        answerAccumMs = 0
        _uiState.update { it.copy(phase = RoomPhase.PROCESSING, notice = RECONNECTING, transcript = null) }
        connect()
    }

    /** 오류 화면에서 "다시 연결". */
    fun retryConnection() {
        if (_uiState.value.error == null) return
        terminal = false
        reconnectUsed = false
        _uiState.update { it.copy(error = null, errorRetryable = false, phase = RoomPhase.PROCESSING, notice = CONNECTING) }
        startTicker()
        connect()
    }

    private fun fail(error: AppError) {
        terminal = true
        stopTicker()
        speechJob?.cancel()
        speaker.stop()
        stopRecordingAsync()
        closeLive()
        _uiState.update {
            it.copy(error = error.message, errorRetryable = error.code !in PERMANENT_ERRORS, notice = null)
        }
    }

    private fun closeLive() {
        val l = live ?: return
        live = null
        appScope.launch { runCatching { l.close() } }
    }

    // ---- 이벤트 ----

    private fun handle(event: InterviewEvent) {
        if (terminal) return
        when (event) {
            is InterviewEvent.Question -> onQuestion(event)
            is InterviewEvent.Filler -> {
                _uiState.update { it.copy(notice = event.text) }
                speak(event.text) {}
            }
            is InterviewEvent.Transcript ->
                if (event.questionId == questionId) _uiState.update { it.copy(transcript = event.text, hasAnswer = it.hasAnswer || event.text.isNotBlank()) }
            is InterviewEvent.Degraded -> _uiState.update { it.copy(notice = DEGRADED) }
            InterviewEvent.Finished -> onFinished()
            is InterviewEvent.Failed -> onFailed(event.error)
        }
    }

    private fun onQuestion(q: InterviewEvent.Question) {
        reconnectUsed = false
        stopRecordingAsync()
        answerPaused = false
        answerAccumMs = 0
        questionId = q.questionId
        _uiState.update {
            it.copy(
                number = q.number,
                total = q.total,
                question = q.text,
                transcript = null,
                phase = RoomPhase.ASKING,
                notice = q.lead,
                category = if (q.depth > 0) FOLLOW_UP else null,
                answerElapsedText = clock(0),
            )
        }
        // 모른다고 답했을 때처럼 면접관이 먼저 한마디 하면 그 말과 질문을 이어서 읽는다.
        speakQuestion(q.questionId, q.text, q.lead)
    }

    private fun speakQuestion(id: String, text: String, lead: String? = null) = speak(if (lead.isNullOrBlank()) text else "$lead $text") {
        // 다 읽었을 때 아직 이 질문을 듣는 중이면 답변을 받을 수 있다.
        if (questionId == id && _uiState.value.phase == RoomPhase.ASKING) {
            _uiState.update { it.copy(phase = RoomPhase.READY, notice = if (it.notice == lead) null else it.notice) }
            armAutoListen()
        }
    }

    /** 전화면접: 질문이 끝나면 버튼 없이 바로 듣기 시작한다. 마이크 권한이 아직 없으면 화면이 권한을 받은 뒤 [onMicPermission]이 이어 준다. */
    private fun armAutoListen(delayMs: Long = 0) {
        if (!config.phoneCall || !micAllowed) return
        viewModelScope.launch {
            if (delayMs > 0) delay(delayMs)
            if (_uiState.value.phase == RoomPhase.READY && !terminal) startAnswer()
        }
    }

    /** 화면이 마이크 권한 결과를 알려 준다. 허용됐고 전화면접이 이미 답변을 기다리고 있으면 바로 듣기 시작한다. */
    fun onMicPermission(granted: Boolean) {
        micAllowed = granted
        if (granted) armAutoListen()
    }

    private fun speak(text: String, onDone: () -> Unit) {
        speechJob?.cancel()
        speechJob = viewModelScope.launch {
            speaker.speak(text)
            onDone()
        }
    }

    private fun onFinished() {
        terminal = true
        stopTicker()
        speechJob?.cancel()
        speaker.stop()
        stopRecordingAsync()
        closeLive()
        _uiState.update { it.copy(phase = RoomPhase.FINISHED, notice = null) }
    }

    private fun onFailed(error: AppError) {
        when (error.code) {
            "answer_empty", "stt_unavailable", "wrong_question", "bad_event" -> {
                if (swallowEmpty && error.code == "answer_empty") {
                    swallowEmpty = false
                    return
                }
                answerPaused = false
                answerAccumMs = 0
                stopRecordingAsync()
                _uiState.update { it.copy(phase = RoomPhase.READY, notice = error.message) }
                armAutoListen(RETRY_LISTEN_MS)
            }
            "answer_too_long" -> {
                // 서버가 120초 뒤 데이터를 버리고 거기까지만 처리한다. 녹음 중이면 답변을 마치고, 아니면 안내만 한다.
                if (_uiState.value.phase == RoomPhase.LISTENING) endAnswer(error.message) else _uiState.update { it.copy(notice = error.message) }
            }
            in PERMANENT_ERRORS, "session_busy" -> fail(error)
            // 서버 코드가 아닌 전송 오류(연결 끊김 등)는 한 번 다시 연결해 본다.
            else -> onConnectionLost(error)
        }
    }

    // ---- 답변 ----

    /** 질문을 다시 읽는다. */
    fun replay() {
        val state = _uiState.value
        val id = questionId ?: return
        if (state.phase != RoomPhase.READY) return
        _uiState.update { it.copy(phase = RoomPhase.ASKING, notice = null) }
        speakQuestion(id, state.question)
    }

    /** 답변 시작(또는 일시정지 뒤 이어서 녹음). 마이크 권한은 화면이 먼저 확인한다. */
    fun startAnswer() {
        val state = _uiState.value
        val id = questionId ?: return
        val l = live ?: return
        if (state.phase != RoomPhase.READY || terminal) return
        speechJob?.cancel()
        speaker.stop()
        val resuming = answerPaused
        answerPaused = false
        segmentStartMs = clockMs()
        if (!resuming) {
            speechChunks = 0
            silentChunks = 0
            totalChunks = 0
        }
        endingByVoice = false
        _uiState.update {
            it.copy(
                phase = RoomPhase.LISTENING,
                notice = null,
                transcript = null,
                answerElapsedText = if (resuming) it.answerElapsedText else clock(0),
            )
        }
        val gen = generation
        val previousStop = stopJob
        recordJob = viewModelScope.launch {
            previousStop?.join()
            if (!resuming) {
                l.sendAnswerStart(id).onFailure {
                    if (gen == generation) onConnectionLost(it.asAppError())
                    return@launch
                }
            }
            try {
                val chunkBytes = if (config.phoneCall) VAD_CHUNK_BYTES else AudioRecorder.CHUNK_BYTES
                recorder.record(chunkBytes) { chunk ->
                    l.sendAudio(chunk)
                    if (config.phoneCall) watchVoice(chunk)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onRecordingFailed(l, id)
            }
        }
    }

    /** 전화면접: 말을 시작한 뒤 잠깐 조용하면(또는 한참 말이 없으면) 답변을 마친다. 녹음 스레드에서 불리므로 마무리는 메인에서 한다. */
    private fun watchVoice(chunk: ByteArray) {
        if (endingByVoice) return
        totalChunks++
        if (pcmRms(chunk) >= VOICE_RMS) {
            speechChunks++
            silentChunks = 0
        } else {
            silentChunks++
        }
        val spoke = speechChunks >= MIN_SPEECH_CHUNKS
        if ((spoke && silentChunks >= END_SILENCE_CHUNKS) || (!spoke && totalChunks >= NO_SPEECH_CHUNKS)) {
            endingByVoice = true
            viewModelScope.launch { endAnswer() }
        }
    }

    /** 마이크를 열 수 없다: 서버의 열린 답변을 비우고 안내한다. */
    private fun onRecordingFailed(l: LiveInterview, id: String) {
        if (_uiState.value.phase != RoomPhase.LISTENING) return
        recordJob = null
        answerPaused = false
        answerAccumMs = 0
        swallowEmpty = true
        _uiState.update { it.copy(phase = RoomPhase.READY, notice = MIC_FAILED) }
        viewModelScope.launch { l.sendAnswerEnd(id, 0) }
    }

    /** 마이크 권한이 거절됐다. */
    fun onMicDenied() {
        _uiState.update { it.copy(notice = MIC_DENIED) }
    }

    /** 답변 완료. */
    fun endAnswer() = endAnswer(null)

    private fun endAnswer(notice: String?) {
        if (_uiState.value.phase != RoomPhase.LISTENING) return
        val id = questionId ?: return
        val l = live ?: return
        val durationMs = answerMs()
        answerPaused = false
        _uiState.update { it.copy(phase = RoomPhase.PROCESSING, notice = notice) }
        val stop = stopRecordingAsync()
        val gen = generation
        viewModelScope.launch {
            stop.join() // 마지막 조각까지 보낸 뒤에 끝을 알린다.
            l.sendAnswerEnd(id, durationMs.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()).onFailure {
                if (gen == generation) onConnectionLost(it.asAppError())
            }
        }
    }

    /** 연습 모드 일시정지: 녹음을 멈추고, 답변하기를 누르면 같은 답변에 이어서 녹음한다. */
    fun pause() {
        if (_uiState.value.phase != RoomPhase.LISTENING || !config.practice) return
        answerAccumMs = answerMs()
        answerPaused = true
        stopRecordingAsync()
        _uiState.update { it.copy(phase = RoomPhase.READY, notice = PAUSED) }
    }

    /** 면접을 일찍 끝낸다(확인 창을 거친 뒤). 서버가 `finished`를 보내면 FINISHED가 된다. */
    fun finishEarly() {
        val l = live ?: return
        if (terminal || _uiState.value.phase == RoomPhase.FINISHED) return
        speechJob?.cancel()
        speaker.stop()
        answerPaused = false
        _uiState.update { it.copy(endedEarly = true, phase = RoomPhase.PROCESSING, notice = FINISHING) }
        val stop = stopRecordingAsync()
        val gen = generation
        viewModelScope.launch {
            stop.join()
            l.finish().onFailure { if (gen == generation) onConnectionLost(it.asAppError()) }
        }
    }

    // ---- 녹음·시간 ----

    /** 녹음 코루틴을 취소하고 남은 조각을 보낸 뒤 끝나는 작업을 돌려준다. */
    private fun stopRecordingAsync(): Job {
        val job = recordJob
        recordJob = null
        val previous = stopJob
        val stop = viewModelScope.launch {
            previous?.join()
            job?.cancelAndJoin()
        }
        stopJob = stop
        return stop
    }

    private fun answerMs(): Long =
        answerAccumMs + if (_uiState.value.phase == RoomPhase.LISTENING) clockMs() - segmentStartMs else 0L

    private fun tick() {
        if (terminal) return
        val state = _uiState.value
        if (questionId != null && state.phase != RoomPhase.FINISHED && !answerPaused) elapsedSeconds++
        val answerMs = answerMs()
        _uiState.update {
            it.copy(
                elapsedText = if (config.practice) clock(elapsedSeconds) else null,
                answerElapsedText = if (state.phase == RoomPhase.LISTENING) clock((answerMs / 1_000).toInt()) else it.answerElapsedText,
            )
        }
        if (state.phase == RoomPhase.LISTENING && answerMs >= MAX_ANSWER_MS) endAnswer(TOO_LONG)
    }

    private fun startTicker() {
        stopTicker()
        tickJob = viewModelScope.launch {
            while (true) {
                delay(1_000)
                tick()
            }
        }
    }

    private fun stopTicker() {
        tickJob?.cancel()
        tickJob = null
    }

    private fun clock(seconds: Int) = "%02d:%02d".format(seconds / 60, seconds % 60)

    private fun Throwable.asAppError() = this as? AppError ?: AppError.unknown(this)

    /** 녹음·읽기·소켓을 모두 정리한다. 화면을 떠날 때([onCleared]) 불린다. */
    fun release() {
        terminal = true
        stopTicker()
        listenJob?.cancel()
        speechJob?.cancel()
        recordJob?.cancel()
        speaker.shutdown()
        closeLive()
    }

    override fun onCleared() {
        release()
    }

    companion object {
        const val MAX_ANSWER_MS = 120_000L

        /** 전화면접 말 끝 감지용 조각(16kHz·16bit 모노로 0.25초)과 판단 기준. */
        const val VAD_CHUNK_BYTES = 8_000
        private const val CHUNKS_PER_SECOND = 4
        const val VOICE_RMS = 600.0
        const val MIN_SPEECH_CHUNKS = 2
        const val END_SILENCE_CHUNKS = 2 * CHUNKS_PER_SECOND
        const val NO_SPEECH_CHUNKS = 15 * CHUNKS_PER_SECOND
        private const val RETRY_LISTEN_MS = 400L
        const val FOLLOW_UP = "꼬리질문"
        const val CONNECTING = "면접관과 연결하고 있어요."
        const val RECONNECTING = "연결이 끊겨 다시 연결하고 있어요."
        const val DEGRADED = "지금은 꼬리질문 없이 다음 질문으로 진행해요."
        const val PAUSED = "일시정지했어요. 답변 시작을 누르면 이어서 녹음해요."
        const val FINISHING = "면접을 마무리하고 있어요."
        const val TOO_LONG = "답변은 120초까지 가능해요. 여기까지 내용으로 마무리했어요."
        const val MIC_FAILED = "마이크를 열 수 없어요. 다른 앱이 마이크를 쓰고 있지 않은지 확인하고 다시 답변해 주세요."
        const val MIC_DENIED = "마이크 권한이 있어야 답변할 수 있어요. 설정에서 허용해 주세요."

        /** 다시 연결해도 소용없는 오류. */
        private val PERMANENT_ERRORS = setOf("not_found", "ai_unconfigured", "no_questions")
    }
}

/** 16bit 리틀엔디언 PCM 조각의 소리 크기(RMS). 0~32768. */
internal fun pcmRms(pcm: ByteArray): Double {
    val samples = pcm.size / 2
    if (samples == 0) return 0.0
    var sum = 0.0
    for (i in 0 until samples) {
        val v = (pcm[2 * i].toInt() and 0xFF) or (pcm[2 * i + 1].toInt() shl 8)
        sum += v.toDouble() * v
    }
    return kotlin.math.sqrt(sum / samples)
}
