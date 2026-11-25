package moe.misakachan.chapssalddeok.presentation.report

import moe.misakachan.chapssalddeok.domain.report.ReportMetric
import moe.misakachan.chapssalddeok.ui.component.AppTone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId

class ReportMapperTest {
    private val zone = ZoneId.of("Asia/Seoul")

    @Test fun mapsVerdictScoreMetaAndGoal() {
        val ui = report(questions = listOf(question(1), question(1, depth = 1), question(2))).toUiState("백엔드", zone)
        assertTrue(ui.pass)
        assertEquals("찹쌀떡", ui.verdictLabel)
        assertEquals(77, ui.overallScore)
        assertEquals("2026.11.10 · 백엔드 · 2문항", ui.meta)
        assertEquals("총평", ui.summary)
        assertEquals("다음 목표", ui.nextGoal)
        assertEquals(ReportPhase.Summary, ui.phase)
        assertFalse(report(pass = false).toUiState(null, zone).pass)
    }

    @Test fun metaOmitsMissingJobRole() {
        assertEquals("2026.11.10 · 1문항", report().toUiState(null, zone).meta)
    }

    @Test fun metricsShowOnlyPresentOnesWithUnits() {
        val metrics = mapOf(
            "speech_rate_spm" to ReportMetric(312.4, "spm"),
            "filler_count" to ReportMetric(7.0, "회"),
            "gaze_front_ratio" to ReportMetric(0.764, null),
        )
        val ui = report(metrics = metrics, questions = listOf(question(1, durationMs = 84_000))).toUiState(null, zone)
        assertEquals(
            listOf("평균 답변 시간" to "1:24분:초", "말 속도" to "312음절/분", "간투사" to "7회", "정면 응시" to "76%"),
            ui.speechMetrics,
        )
    }

    @Test fun voiceOnlyReportHasNoGazeOrPosture() {
        val ui = report(metrics = mapOf("speech_rate_spm" to ReportMetric(300.0, "spm")), questions = listOf(question(1, durationMs = null))).toUiState(null, zone)
        assertEquals(listOf("말 속도" to "300음절/분"), ui.speechMetrics)
    }

    @Test fun ncsScoresMapPresentKeys() {
        val ui = report(metrics = mapOf("ncs_communication" to ReportMetric(80.4, null), "ncs_work_ethic" to ReportMetric(70.0, null))).toUiState(null, zone)
        assertEquals(listOf("의사소통능력" to 80, "직업윤리" to 70), ui.ncsScores)
    }

    @Test fun ratedQuestionKeepsServerLabelAndNotes() {
        val q = report(questions = listOf(question(2, depth = 1))).toUiState(null, zone).questions.single()
        assertEquals("보완해봐요", q.badge)
        assertEquals(AppTone.Error, q.badgeTone)
        assertEquals("답변 2", q.answerQuote)
        assertEquals("잘함", q.strength)
        assertEquals("더 구체적으로", q.improvement)
        assertEquals(1, q.depth)
        assertEquals("질문 2", q.prompt)
        assertTrue(q.title.startsWith("↳ "))
    }

    @Test fun partialReportHasUnratedQuestionsAndNoGoal() {
        val ui = report(contentEvaluated = false, summary = null, nextGoal = null, questions = listOf(question(1, rated = false, answer = null)))
            .toUiState(null, zone)
        assertFalse(ui.contentEvaluated)
        assertEquals("", ui.summary)
        assertNull(ui.nextGoal)
        val q = ui.questions.single()
        assertEquals("평가 없음", q.badge)
        assertEquals(AppTone.Neutral, q.badgeTone)
        assertNull(q.answerQuote)
        assertNull(q.strength)
        assertNull(q.improvement)
    }
}
