package moe.misakachan.chapssalddeok.presentation.navigation

import java.time.LocalDateTime
import moe.misakachan.chapssalddeok.presentation.interview.InterviewLength
import moe.misakachan.chapssalddeok.presentation.interview.RoomPhase
import org.junit.Assert.*
import org.junit.Test

class SampleSessionTest {
    @Test fun completedResultsKeepTheirIdentityAndSetupSnapshot() {
        val session = SampleSession()
        session.setup = session.setup.copy(jobRole = "Android", length = InterviewLength.SHORT)
        session.start()
        // An edit after starting must not rewrite the running interview's job.
        session.setup = session.setup.copy(jobRole = "Backend")
        val firstTime = LocalDateTime.of(2026, 12, 1, 10, 0)
        session.finish(firstTime)
        val first = session.latestResult
        assertEquals(firstTime, first.completedAt)
        assertEquals("Android", first.jobRole)
        assertEquals(RoomPhase.FINISHED, session.room.phase)
        assertEquals(first.id, session.finishedInterviewId)

        // Duplicate callbacks, including a late processing callback, must not add records.
        session.finish(firstTime.plusMinutes(1))
        session.answer()
        assertEquals(3, session.results.size)

        session.start()
        session.finish(firstTime.plusHours(1))
        val second = session.latestResult
        assertNotEquals(first.id, second.id)
        assertEquals("Backend", second.jobRole)
        session.setup = session.setup.copy(jobRole = "Designer")
        assertEquals(first, session.result(first.id))
        assertEquals(second, session.result(second.id))
        assertEquals(second.id, session.latestResult.id)
        assertEquals("Android", session.result(first.id)!!.toHistoryEntry().jobRole)
        assertEquals("2026-12-01", first.toHistoryEntry().date)
    }

    @Test fun lastAnswerSavesWithoutOpeningTheReport() {
        val session = SampleSession()
        session.setup = session.setup.copy(length = InterviewLength.SHORT, jobRole = "QA", followUp = false)
        session.start()
        val before = session.results.size
        repeat(3) { session.answer() }
        assertEquals(RoomPhase.FINISHED, session.room.phase)
        assertEquals(before + 1, session.results.size)
        val result = session.result(session.finishedInterviewId!!)!!
        assertEquals("QA", result.jobRole)
        assertEquals(result.report.overallScore, result.toHistoryEntry().overallScore)
        assertEquals(result.report.pass, result.toHistoryEntry().pass)
        session.answer()
        session.finish()
        assertEquals(before + 1, session.results.size)
    }

    @Test fun followUpOptionChangesTheQuestionsAndKeepsItsStartSnapshot() {
        val session = SampleSession()
        session.setup = session.setup.copy(length = InterviewLength.SHORT, followUp = true)
        session.start()
        assertEquals(5, session.room.total)
        session.setup = session.setup.copy(followUp = false)
        session.answer()
        assertTrue(session.room.question.contains("직접 내린 결정"))
        session.finish()
        assertEquals(5, session.latestResult.report.questions.size)
        session.start()
        assertEquals(3, session.room.total)
    }

    @Test fun microphoneAndCameraErrorsPreventStarting() {
        val session = SampleSession()
        assertFalse(session.setup.canStart) // 이력서를 고르기 전
        session.setup = session.setup.copy(selectedResumeId = "server-resume-id")
        assertTrue(session.setup.canStart)
        session.setup = session.setup.copy(environment = session.setup.environment.copy(micDetected = false))
        assertFalse(session.setup.canStart)
        session.setup = session.setup.copy(environment = session.setup.environment.copy(micDetected = true, cameraReady = false))
        assertFalse(session.setup.canStart)
        session.setup = session.setup.copy(media = moe.misakachan.chapssalddeok.presentation.interview.InterviewMedia.VOICE)
        assertTrue(session.setup.canStart)
    }

    @Test fun voiceResultKeepsMediaDurationAndQuestionPrompts() {
        val session = SampleSession()
        session.setup = session.setup.copy(media = moe.misakachan.chapssalddeok.presentation.interview.InterviewMedia.VOICE)
        session.start("구체적인 결정을 설명해주세요.")
        repeat(65) { session.tick() }
        session.setup = session.setup.copy(media = moe.misakachan.chapssalddeok.presentation.interview.InterviewMedia.VIDEO)
        session.finish()
        val result = session.latestResult
        assertEquals("음성 면접", result.media)
        assertEquals("1분 5초", result.toHistoryEntry().duration)
        assertFalse(result.report.speechMetrics.any { it.first == "정면 응시" || it.first == "자세 안정" })
        assertEquals("구체적인 결정을 설명해주세요.", result.report.questions.single().prompt)
    }

    @Test fun openingAnOlderResultDoesNotChangeLatestResult() {
        val session = SampleSession()
        val latest = session.latestResult
        val older = session.result("s2")!!
        assertEquals(52, older.report.overallScore)
        assertFalse(older.report.pass)
        assertEquals(latest, session.latestResult)
        assertNull(session.result("missing"))
    }
}
