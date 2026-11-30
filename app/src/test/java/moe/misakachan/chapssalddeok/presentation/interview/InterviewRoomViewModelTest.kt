package moe.misakachan.chapssalddeok.presentation.interview

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import moe.misakachan.chapssalddeok.domain.error.AppError
import moe.misakachan.chapssalddeok.domain.interview.InterviewEvent
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class InterviewRoomViewModelTest {
    private val scheduler = TestCoroutineScheduler()
    private val dispatcher = UnconfinedTestDispatcher(scheduler)

    private val live = FakeLive()
    private val speaker = FakeSpeaker()
    private val recorder = FakeRecorder()
    private val configs = InterviewLaunchConfigs()
    private val created = mutableListOf<InterviewRoomViewModel>()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)

    @After fun tearDown() {
        created.forEach { it.release() }
        Dispatchers.resetMain()
    }

    private fun room(repo: FakeInterviews = FakeInterviews(mutableListOf(live))): InterviewRoomViewModel =
        InterviewRoomViewModel("sess", repo, speaker, recorder, configs, { scheduler.currentTime }, CoroutineScope(dispatcher))
            .also { created += it }

    private fun question(id: String = "q1", number: Int = 1, depth: Int = 0, text: String = "자기소개를 해 주세요.") =
        InterviewEvent.Question(id, number, depth, number, 3, text)

    private fun InterviewRoomViewModel.state() = uiState.value

    /** 틱 타이머가 끝없이 도므로, 본문이 끝나면 ViewModel을 정리해 가상 시간이 멈추게 한다. */
    private fun roomTest(body: suspend () -> Unit) = runTest(dispatcher) {
        try {
            body()
        } finally {
            created.forEach { it.release() }
        }
    }

    @Test fun showsConnectingUntilTheFirstQuestion() = roomTest {
        val vm = room()
        assertEquals(RoomPhase.PROCESSING, vm.state().phase)
        assertEquals(InterviewRoomViewModel.CONNECTING, vm.state().notice)
    }

    @Test fun launchConfigDrivesPresentation() = roomTest {
        configs.put("sess", RoomLaunchConfig(practice = false, video = true, immersive = true, face = "웃는 찹쌀떡", jobRole = "백엔드"))
        val s = room().state()
        assertEquals("실전 모드", s.modeLabel)
        assertNull(s.elapsedText)
        assertFalse(s.pausable)
        assertTrue(s.cameraOn)
        assertTrue(s.immersive)
        assertEquals("웃는 찹쌀떡", s.interviewerFace)
    }

    @Test fun questionIsSpokenThenBecomesReady() = roomTest {
        speaker.autoFinish = false
        val vm = room()
        live.emit(question(depth = 1))
        val asking = vm.state()
        assertEquals(RoomPhase.ASKING, asking.phase)
        assertEquals("자기소개를 해 주세요.", asking.question)
        assertEquals(1, asking.number)
        assertEquals(3, asking.total)
        assertEquals("꼬리질문", asking.category)
        assertEquals(listOf("자기소개를 해 주세요."), speaker.spoken)
        speaker.gate.complete(Unit)
        assertEquals(RoomPhase.READY, vm.state().phase)
    }

    @Test fun replayReSpeaksTheQuestion() = roomTest {
        val vm = room()
        live.emit(question())
        assertEquals(RoomPhase.READY, vm.state().phase)
        vm.replay()
        assertEquals(listOf("자기소개를 해 주세요.", "자기소개를 해 주세요."), speaker.spoken)
        assertEquals(RoomPhase.READY, vm.state().phase)
    }

    @Test fun answerSendsStartAudioAndEndWithDuration() = roomTest {
        val vm = room()
        live.emit(question())
        vm.startAnswer()
        assertEquals(RoomPhase.LISTENING, vm.state().phase)
        assertEquals(listOf("start:q1"), live.sent)
        assertEquals(1, live.audio.size)
        scheduler.advanceTimeBy(5_000)
        scheduler.runCurrent()
        assertEquals("00:05", vm.state().answerElapsedText)
        vm.endAnswer()
        assertEquals(RoomPhase.PROCESSING, vm.state().phase)
        assertEquals(listOf("start:q1", "end:q1:5000"), live.sent)
        assertFalse(recorder.recording)

        live.emit(InterviewEvent.Transcript("q1", "안녕하세요"))
        assertEquals("안녕하세요", vm.state().transcript)
        live.emit(question("q2", 2, text = "다음 질문"))
        assertEquals(RoomPhase.READY, vm.state().phase)
        assertEquals("다음 질문", vm.state().question)
        assertNull(vm.state().transcript)
        assertEquals(2, vm.state().number)
    }

    @Test fun startAnswerIsIgnoredUnlessReady() = roomTest {
        speaker.autoFinish = false
        val vm = room()
        live.emit(question())
        vm.startAnswer() // 아직 질문을 읽는 중
        assertEquals(RoomPhase.ASKING, vm.state().phase)
        assertTrue(live.sent.isEmpty())
    }

    @Test fun pauseKeepsTheSameAnswerOpen() = roomTest {
        val vm = room()
        live.emit(question())
        vm.startAnswer()
        vm.pause()
        assertEquals(RoomPhase.READY, vm.state().phase)
        assertEquals(InterviewRoomViewModel.PAUSED, vm.state().notice)
        assertFalse(recorder.recording)
        vm.startAnswer()
        assertEquals(RoomPhase.LISTENING, vm.state().phase)
        assertEquals(listOf("start:q1"), live.sent) // answer.start는 한 번만
        assertEquals(2, recorder.starts)
    }

    @Test fun answerStopsAutomaticallyAfter120Seconds() = roomTest {
        val vm = room()
        live.emit(question())
        vm.startAnswer()
        scheduler.advanceTimeBy(120_000)
        scheduler.runCurrent()
        assertEquals(RoomPhase.PROCESSING, vm.state().phase)
        assertEquals(listOf("start:q1", "end:q1:120000"), live.sent)
        assertEquals(InterviewRoomViewModel.TOO_LONG, vm.state().notice)
    }

    @Test fun recoverableErrorReturnsToReadyWithMessage() = roomTest {
        val vm = room()
        live.emit(question())
        vm.startAnswer()
        vm.endAnswer()
        live.emit(InterviewEvent.Failed(AppError.fromCode("answer_empty")))
        assertEquals(RoomPhase.READY, vm.state().phase)
        assertEquals(AppError.fromCode("answer_empty").message, vm.state().notice)
        assertNull(vm.state().error)
        // 같은 질문에 다시 답할 수 있다.
        vm.startAnswer()
        assertEquals(RoomPhase.LISTENING, vm.state().phase)
        assertEquals(listOf("start:q1", "end:q1:0", "start:q1"), live.sent)
    }

    @Test fun sttUnavailableAndWrongQuestionAlsoReturnToReady() = roomTest {
        val vm = room()
        live.emit(question())
        listOf("stt_unavailable", "wrong_question").forEach { code ->
            vm.startAnswer()
            vm.endAnswer()
            live.emit(InterviewEvent.Failed(AppError.fromCode(code)))
            assertEquals(code, RoomPhase.READY, vm.state().phase)
        }
    }

    @Test fun recordingFailureReturnsToReadyAndClosesTheOpenAnswer() = roomTest {
        recorder.failure = SecurityException("no mic")
        val vm = room()
        live.emit(question())
        vm.startAnswer()
        assertEquals(RoomPhase.READY, vm.state().phase)
        assertEquals(InterviewRoomViewModel.MIC_FAILED, vm.state().notice)
        assertEquals(listOf("start:q1", "end:q1:0"), live.sent)
        // 서버가 돌려주는 answer_empty는 이미 안내한 뒤라 덮어쓰지 않는다.
        live.emit(InterviewEvent.Failed(AppError.fromCode("answer_empty")))
        assertEquals(InterviewRoomViewModel.MIC_FAILED, vm.state().notice)
    }

    @Test fun fillerAndDegradedShowNotices() = roomTest {
        val vm = room()
        live.emit(question())
        vm.startAnswer()
        vm.endAnswer()
        live.emit(InterviewEvent.Filler("좋은 답변이에요. 잠시만요."))
        assertEquals("좋은 답변이에요. 잠시만요.", vm.state().notice)
        assertEquals("좋은 답변이에요. 잠시만요.", speaker.spoken.last())
        assertEquals(RoomPhase.PROCESSING, vm.state().phase)
        live.emit(InterviewEvent.Degraded("follow_up_unavailable"))
        assertEquals(InterviewRoomViewModel.DEGRADED, vm.state().notice)
    }

    @Test fun finishedEventEndsTheInterview() = roomTest {
        val vm = room()
        live.emit(question())
        live.emit(InterviewEvent.Finished)
        assertEquals(RoomPhase.FINISHED, vm.state().phase)
        assertFalse(vm.state().endedEarly)
        assertTrue(live.closed)
    }

    @Test fun earlyFinishAsksTheServerAndWaitsForFinished() = roomTest {
        val vm = room()
        live.emit(question())
        vm.startAnswer()
        vm.finishEarly()
        assertTrue(live.finished)
        assertTrue(vm.state().endedEarly)
        assertEquals(RoomPhase.PROCESSING, vm.state().phase)
        assertFalse(recorder.recording)
        live.emit(InterviewEvent.Finished)
        assertEquals(RoomPhase.FINISHED, vm.state().phase)
        assertTrue(vm.state().endedEarly)
    }

    @Test fun fatalServerErrorsShowAnErrorState() = roomTest {
        val vm = room()
        live.emit(InterviewEvent.Failed(AppError.fromCode("session_busy")))
        assertEquals(AppError.fromCode("session_busy").message, vm.state().error)
        assertTrue(vm.state().errorRetryable)

        val other = FakeLive()
        val vm2 = InterviewRoomViewModel("sess", FakeInterviews(mutableListOf(other)), speaker, recorder, configs, { 0 }, CoroutineScope(dispatcher))
            .also { created += it }
        other.emit(InterviewEvent.Failed(AppError.fromCode("not_found")))
        assertNotNull(vm2.state().error)
        assertFalse(vm2.state().errorRetryable)
    }

    @Test fun connectionLossReconnectsOnceThenFails() = roomTest {
        val second = FakeLive()
        val repo = FakeInterviews(mutableListOf(live, second))
        val vm = room(repo)
        live.emit(question())
        live.channel.close() // 연결이 끊김
        assertEquals(2, repo.connects)
        assertEquals(InterviewRoomViewModel.RECONNECTING, vm.state().notice)
        assertNull(vm.state().error)
        assertTrue(live.closed)

        second.emit(question(text = "이어서 같은 질문"))
        assertEquals("이어서 같은 질문", vm.state().question)
        assertEquals(RoomPhase.READY, vm.state().phase)

        // 질문이 다시 오면 재연결 기회가 새로 생긴다. 이번에는 다시 연결이 안 되므로 오류.
        second.channel.close()
        assertEquals(3, repo.connects)
        assertEquals(AppError.network().message, vm.state().error)
    }

    @Test fun secondDropWithoutQuestionIsFatal() = roomTest {
        val second = FakeLive()
        val repo = FakeInterviews(mutableListOf(live, second))
        val vm = room(repo)
        live.channel.close()
        second.channel.close()
        assertEquals(2, repo.connects)
        assertEquals(AppError.network().message, vm.state().error)
        assertTrue(vm.state().errorRetryable)
    }

    @Test fun retryConnectionClearsTheError() = roomTest {
        val repo = FakeInterviews(mutableListOf())
        val vm = room(repo)
        assertNotNull(vm.state().error)
        val again = FakeLive()
        repo.lives.add(again)
        vm.retryConnection()
        assertNull(vm.state().error)
        again.emit(question())
        assertEquals(RoomPhase.READY, vm.state().phase)
    }

    @Test fun releaseStopsEverything() = roomTest {
        val vm = room()
        live.emit(question())
        vm.startAnswer()
        vm.release()
        scheduler.runCurrent()
        assertTrue(speaker.shutdownCalled)
        assertTrue(live.closed)
        assertFalse(recorder.recording)
    }

    // ---- 전화면접·모른다고 답했을 때·답변 없음 ----

    private fun loud() = ByteArray(8_000) { i -> if (i % 2 == 0) 0 else 40 } // 16bit 값 약 10240
    private fun quiet() = ByteArray(8_000)

    @Test fun questionLeadIsSpokenBeforeTheQuestion() = roomTest {
        val vm = room()
        live.emit(InterviewEvent.Question("q2", 2, 0, 2, 3, "다음 질문", lead = "괜찮아요."))
        assertEquals(listOf("괜찮아요. 다음 질문"), speaker.spoken)
        assertEquals("다음 질문", vm.state().question)
    }

    @Test fun phoneCallListensRightAfterTheQuestionWithoutAButton() = roomTest {
        configs.put("sess", RoomLaunchConfig(practice = false, phoneCall = true))
        val vm = room()
        vm.onMicPermission(true)
        live.emit(question())
        assertEquals(RoomPhase.LISTENING, vm.state().phase)
        assertEquals(listOf("start:q1"), live.sent)
    }

    @Test fun phoneCallWaitsForTheMicrophoneBeforeListening() = roomTest {
        configs.put("sess", RoomLaunchConfig(practice = false, phoneCall = true))
        val vm = room()
        live.emit(question())
        assertEquals(RoomPhase.READY, vm.state().phase)
        vm.onMicPermission(true)
        assertEquals(RoomPhase.LISTENING, vm.state().phase)
    }

    @Test fun phoneCallEndsTheAnswerWhenTheSpeakerGoesQuiet() = roomTest {
        configs.put("sess", RoomLaunchConfig(practice = false, phoneCall = true))
        recorder.chunks = List(4) { loud() } + List(8) { quiet() }
        val vm = room()
        vm.onMicPermission(true)
        live.emit(question())
        assertEquals(RoomPhase.PROCESSING, vm.state().phase)
        assertTrue(live.sent.last().startsWith("end:q1"))
    }

    @Test fun phoneCallKeepsListeningWhileTheSpeakerPausesBriefly() = roomTest {
        configs.put("sess", RoomLaunchConfig(practice = false, phoneCall = true))
        recorder.chunks = List(4) { loud() } + List(3) { quiet() } + List(4) { loud() }
        val vm = room()
        vm.onMicPermission(true)
        live.emit(question())
        assertEquals(RoomPhase.LISTENING, vm.state().phase)
    }

    @Test fun answerWithoutAnyTranscriptHasNoReport() = roomTest {
        val vm = room()
        live.emit(question())
        vm.finishEarly()
        live.emit(InterviewEvent.Finished)
        assertEquals(RoomPhase.FINISHED, vm.state().phase)
        assertFalse(vm.state().hasAnswer)
    }

    @Test fun recognisedAnswerCountsTowardTheReport() = roomTest {
        val vm = room()
        live.emit(question())
        live.emit(InterviewEvent.Transcript("q1", "안녕하세요"))
        assertTrue(vm.state().hasAnswer)
    }

    @Test fun pcmRmsMeasuresLoudness() {
        assertEquals(0.0, pcmRms(quiet()), 0.0)
        assertTrue(pcmRms(loud()) > InterviewRoomViewModel.VOICE_RMS)
    }
}
