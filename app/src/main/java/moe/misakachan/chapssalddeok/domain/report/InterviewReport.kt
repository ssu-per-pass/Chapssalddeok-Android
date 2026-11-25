package moe.misakachan.chapssalddeok.domain.report

import java.time.Instant

/** `PASS`는 찹쌀떡, `FAIL`은 미역국. 종합 점수 60점 이상이면 PASS. */
enum class Verdict { PASS, FAIL }

/** 질문별 평가. 평가가 없으면(`partial` 리포트) 모델에서는 null이다. */
enum class QuestionRating { GOOD, FAIR, NEEDS_WORK }

data class ReportMetric(val value: Double, val unit: String?)

/** 리포트의 질문 한 줄. 꼬리질문은 [depth]가 1~2이고 [number]는 기본 질문 번호와 같다. */
data class QuestionFeedback(
    val questionId: String,
    val number: Int,
    val depth: Int,
    val question: String,
    val answer: String?,
    val durationMs: Int?,
    val rating: QuestionRating?,
    val ratingLabel: String?,
    val strength: String?,
    val improvement: String?,
)

/** [metrics]는 값이 있는 지표만 키(`speech_rate_spm`, `score_content` 등)로 담는다. */
data class InterviewReport(
    val id: String,
    val sessionId: String,
    val verdict: Verdict,
    val verdictLabel: String,
    val overallScore: Int,
    val summary: String?,
    val strengths: List<String>,
    val improvements: List<String>,
    val nextGoal: String?,
    /** false면 AI 내용 평가 없이(`partial`) 만든 리포트. */
    val contentEvaluated: Boolean,
    val questions: List<QuestionFeedback>,
    val metrics: Map<String, ReportMetric>,
    val createdAt: Instant,
)
