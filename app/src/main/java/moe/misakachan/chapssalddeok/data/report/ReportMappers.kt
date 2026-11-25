package moe.misakachan.chapssalddeok.data.report

import moe.misakachan.chapssalddeok.data.remote.MetricDto
import moe.misakachan.chapssalddeok.data.remote.ReportDto
import moe.misakachan.chapssalddeok.data.remote.ReportQuestionDto
import moe.misakachan.chapssalddeok.data.remote.parseInstant
import moe.misakachan.chapssalddeok.domain.report.InterviewReport
import moe.misakachan.chapssalddeok.domain.report.QuestionFeedback
import moe.misakachan.chapssalddeok.domain.report.QuestionRating
import moe.misakachan.chapssalddeok.domain.report.ReportMetric
import moe.misakachan.chapssalddeok.domain.report.Verdict

/** `PASS`만 합격이고 그 밖의 값은 불합격으로 본다. */
internal fun String.toVerdict(): Verdict = if (this == "PASS") Verdict.PASS else Verdict.FAIL

/** 모르는 등급은 null(평가 없음)로 둔다. */
internal fun String?.toRating(): QuestionRating? = QuestionRating.entries.firstOrNull { it.name == this }

internal fun ReportQuestionDto.toDomain() = QuestionFeedback(
    questionId = questionId,
    number = number,
    depth = depth,
    question = question,
    answer = answer,
    durationMs = durationMs,
    rating = rating.toRating(),
    ratingLabel = ratingLabel,
    strength = strength,
    improvement = improvement,
)

internal fun MetricDto.toDomain() = ReportMetric(value, unit)

internal fun ReportDto.toDomain() = InterviewReport(
    id = id,
    sessionId = sessionId,
    verdict = verdict.toVerdict(),
    verdictLabel = verdictLabel,
    overallScore = overallScore,
    summary = summary,
    strengths = strengths,
    improvements = improvements,
    nextGoal = nextGoal,
    contentEvaluated = contentEvaluated,
    questions = questions.map { it.toDomain() },
    metrics = metrics.mapValues { it.value.toDomain() },
    createdAt = parseInstant(createdAt),
)
