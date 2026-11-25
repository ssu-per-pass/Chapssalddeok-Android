package moe.misakachan.chapssalddeok.data

import moe.misakachan.chapssalddeok.data.interview.toDomain
import moe.misakachan.chapssalddeok.data.interview.toRequest
import moe.misakachan.chapssalddeok.data.phone.toDomain
import moe.misakachan.chapssalddeok.data.remote.HistoryItemDto
import moe.misakachan.chapssalddeok.data.remote.MetricDto
import moe.misakachan.chapssalddeok.data.remote.PhoneScheduleDto
import moe.misakachan.chapssalddeok.data.remote.ReportDto
import moe.misakachan.chapssalddeok.data.remote.ReportQuestionDto
import moe.misakachan.chapssalddeok.data.remote.ResumeDetailDto
import moe.misakachan.chapssalddeok.data.remote.ServerEvent
import moe.misakachan.chapssalddeok.data.remote.parseInstant
import moe.misakachan.chapssalddeok.data.report.toDomain
import moe.misakachan.chapssalddeok.data.resume.toDomain
import moe.misakachan.chapssalddeok.domain.error.AppError
import moe.misakachan.chapssalddeok.domain.interview.InterviewEvent
import moe.misakachan.chapssalddeok.domain.interview.InterviewMode
import moe.misakachan.chapssalddeok.domain.interview.InterviewOptions
import moe.misakachan.chapssalddeok.domain.interview.SessionStatus
import moe.misakachan.chapssalddeok.domain.phone.ScheduleStatus
import moe.misakachan.chapssalddeok.domain.report.QuestionRating
import moe.misakachan.chapssalddeok.domain.report.Verdict
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class MappersTest {
    @Test
    fun `timestamps accept Z and offsets`() {
        assertEquals(Instant.parse("2026-05-01T10:00:00Z"), parseInstant("2026-05-01T10:00:00Z"))
        assertEquals(Instant.parse("2026-05-01T01:00:00Z"), parseInstant("2026-05-01T10:00:00+09:00"))
        assertEquals(Instant.parse("2026-05-01T10:00:00.123456Z"), parseInstant("2026-05-01T10:00:00.123456Z"))
    }

    @Test
    fun `report maps verdict, ratings, questions and metrics`() {
        val dto = ReportDto(
            id = "r1", sessionId = "s1", verdict = "PASS", verdictLabel = "찹쌀떡", overallScore = 77,
            summary = "총평", strengths = listOf("a"), improvements = listOf("b"), nextGoal = "수치로 말하기",
            questions = listOf(
                ReportQuestionDto("q1", 1, 0, "자기소개", "답", 42000, "GOOD", "좋아요", "역할이 분명", "수치 추가"),
                ReportQuestionDto("q1f", 1, 1, "꼬리", null, null, "NEEDS_WORK", "보완해봐요", null, "구체화"),
                ReportQuestionDto("q2", 2, 0, "지원 동기", "답", 1000, "WEIRD"),
            ),
            metrics = mapOf("speech_rate_spm" to MetricDto(312.4, "spm"), "score_content" to MetricDto(80.0)),
            createdAt = "2026-05-01T10:00:00Z",
        )
        val report = dto.toDomain()
        assertEquals(Verdict.PASS, report.verdict)
        assertEquals("찹쌀떡", report.verdictLabel)
        assertEquals("수치로 말하기", report.nextGoal)
        assertTrue(report.contentEvaluated)
        assertEquals(Instant.parse("2026-05-01T10:00:00Z"), report.createdAt)
        assertEquals(listOf(QuestionRating.GOOD, QuestionRating.NEEDS_WORK, null), report.questions.map { it.rating })
        assertEquals(listOf(0, 1, 0), report.questions.map { it.depth })
        assertEquals("좋아요", report.questions[0].ratingLabel)
        assertEquals(42000, report.questions[0].durationMs)
        assertNull(report.questions[1].answer)
        assertEquals(312.4, report.metrics.getValue("speech_rate_spm").value, 0.0)
        assertEquals("spm", report.metrics.getValue("speech_rate_spm").unit)
        assertNull(report.metrics.getValue("score_content").unit)
    }

    @Test
    fun `partial report has no ratings and FAIL verdict`() {
        val dto = ReportDto(
            "r2", "s2", "FAIL", "미역국", 41, contentEvaluated = false,
            questions = listOf(ReportQuestionDto("q1", 1, 0, "질문", "답")),
            createdAt = "2026-05-01T10:00:00Z",
        )
        val report = dto.toDomain()
        assertEquals(Verdict.FAIL, report.verdict)
        assertFalse(report.contentEvaluated)
        assertNull(report.nextGoal)
        assertNull(report.questions.single().rating)
        assertTrue(report.metrics.isEmpty())
    }

    @Test
    fun `history maps optional report fields and enums`() {
        val done = HistoryItemDto("s1", "2026-05-01T10:00:00+09:00", "백엔드", "PHONE", "finished", "PASS", "찹쌀떡", 80, mapOf("score_speech" to 70.5)).toDomain()
        assertEquals(Instant.parse("2026-05-01T01:00:00Z"), done.createdAt)
        assertEquals(InterviewMode.PHONE, done.mode)
        assertEquals(SessionStatus.FINISHED, done.status)
        assertEquals(Verdict.PASS, done.verdict)
        assertEquals(80, done.overallScore)
        assertEquals(70.5, done.metrics.getValue("score_speech"), 0.0)

        val open = HistoryItemDto("s2", "2026-05-02T10:00:00Z", null, "MOCK", "in_progress").toDomain()
        assertNull(open.verdict)
        assertNull(open.overallScore)
        assertEquals(SessionStatus.IN_PROGRESS, open.status)
        assertTrue(open.metrics.isEmpty())
    }

    @Test
    fun `resume detail keeps text and job role`() {
        val detail = ResumeDetailDto("1", "cv.pdf", 12, "2026-05-01T10:00:00Z", "본문", "안드로이드").toDomain()
        assertEquals("본문", detail.text)
        assertEquals("안드로이드", detail.summary.jobRole)
        assertEquals(12, detail.summary.textLength)
    }

    @Test
    fun `phone schedule maps status and time`() {
        val s = PhoneScheduleDto("p1", "r1", null, "2026-05-01T10:00:00Z", "started", "s9").toDomain()
        assertEquals(ScheduleStatus.STARTED, s.status)
        assertEquals("s9", s.sessionId)
        assertEquals(ScheduleStatus.UNKNOWN, PhoneScheduleDto("p2", null, null, "2026-05-01T10:00:00Z", "cancelled").toDomain().status)
    }

    @Test
    fun `interview options become a request with blank job role dropped`() {
        val request = InterviewOptions(resumeId = "r1", jobRole = "  ", mode = InterviewMode.PHONE, questionCount = 3, followUp = false, scheduleId = "p1").toRequest()
        assertNull(request.jobRole)
        assertEquals("PHONE", request.mode)
        assertEquals(3, request.questionCount)
        assertEquals(false, request.followUp)
        assertEquals("p1", request.scheduleId)
    }

    @Test
    fun `server events map to domain events and socket errors become korean`() {
        assertEquals(InterviewEvent.Question("q", 1, 0, 1, 5, "텍스트"), ServerEvent.Question("q", 1, 0, 1, 5, "텍스트").toDomain())
        assertEquals(InterviewEvent.Transcript("q", "t"), ServerEvent.Transcript("q", "t").toDomain())
        assertEquals(InterviewEvent.Finished, ServerEvent.Finished.toDomain())
        val failed = ServerEvent.Error("answer_empty", "too short").toDomain() as InterviewEvent.Failed
        assertEquals("answer_empty", failed.error.code)
        assertEquals(AppError.Kind.INVALID_INPUT, failed.error.kind)
    }
}
