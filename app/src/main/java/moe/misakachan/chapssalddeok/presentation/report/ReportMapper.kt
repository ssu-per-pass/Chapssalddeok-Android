package moe.misakachan.chapssalddeok.presentation.report

import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt
import moe.misakachan.chapssalddeok.domain.report.InterviewReport
import moe.misakachan.chapssalddeok.domain.report.QuestionFeedback
import moe.misakachan.chapssalddeok.domain.report.QuestionRating
import moe.misakachan.chapssalddeok.domain.report.ReportMetric
import moe.misakachan.chapssalddeok.domain.report.Verdict
import moe.misakachan.chapssalddeok.ui.component.AppTone

private val DATE: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy.MM.dd")

/**
 * 서버 리포트를 화면 상태로 옮긴다. [jobRole]은 리포트에 없어서 면접 정보에서 따로 받는다(없으면 줄에서 뺀다).
 * 서버에 없는 값(질문별 평가, 영상·자세 지표 등)은 채우지 않고 비워 둔다.
 * userName과 feedbackVisible은 호출하는 쪽이 채운다.
 */
fun InterviewReport.toUiState(jobRole: String?, zone: ZoneId = ZoneId.systemDefault()): ReportUiState {
    val baseCount = questions.count { it.depth == 0 }
    return ReportUiState(
        pass = verdict == Verdict.PASS,
        verdictLabel = verdictLabel,
        overallScore = overallScore,
        summary = summary.orEmpty(),
        strengths = strengths,
        improvements = improvements,
        speechMetrics = speechMetricsOf(metrics, questions),
        ncsScores = NCS_LABELS.mapNotNull { (key, label) -> metrics[key]?.let { label to it.value.roundToInt() } },
        contentEvaluated = contentEvaluated,
        meta = listOfNotNull(
            createdAt.atZone(zone).format(DATE),
            jobRole?.takeIf { it.isNotBlank() },
            baseCount.takeIf { it > 0 }?.let { "${it}문항" },
        ).joinToString(" · "),
        questions = questions.map { it.toUi() },
        nextGoal = nextGoal?.takeIf { it.isNotBlank() },
        phase = ReportPhase.Summary,
    )
}

/** 값이 있는 지표만 `라벨 to "값단위"` 순서대로 돌려준다(화면이 숫자와 단위를 나누어 그린다). */
internal fun speechMetricsOf(metrics: Map<String, ReportMetric>, questions: List<QuestionFeedback>): List<Pair<String, String>> {
    val durations = questions.mapNotNull { it.durationMs }.filter { it > 0 }
    return listOfNotNull(
        durations.takeIf { it.isNotEmpty() }?.let { "평균 답변 시간" to clock(it.average() / 1000) },
        metrics["speech_rate_spm"]?.let { "말 속도" to "${it.value.roundToInt()}음절/분" },
        metrics["filler_count"]?.let { "간투사" to "${it.value.roundToInt()}회" },
        metrics["repetition_count"]?.let { "반복 표현" to "${it.value.roundToInt()}회" },
        metrics["informal_count"]?.let { "구어체 표현" to "${it.value.roundToInt()}회" },
        metrics["gaze_front_ratio"]?.let { "정면 응시" to "${(it.value * 100).roundToInt()}%" },
        metrics["posture_ratio"]?.let { "자세 안정" to "${(it.value * 100).roundToInt()}%" },
    )
}

private fun clock(seconds: Double): String {
    val total = seconds.roundToInt()
    return "%d:%02d분:초".format(total / 60, total % 60)
}

private fun QuestionFeedback.toUi() = ReportQuestion(
    number = number,
    title = (if (depth > 0) "↳ " else "") + question,
    badge = ratingLabel?.takeIf { it.isNotBlank() } ?: rating?.defaultLabel() ?: "평가 없음",
    badgeTone = when (rating) {
        QuestionRating.GOOD -> AppTone.Success
        QuestionRating.FAIR -> AppTone.Warning
        QuestionRating.NEEDS_WORK -> AppTone.Error
        null -> AppTone.Neutral
    },
    answerQuote = answer?.takeIf { it.isNotBlank() },
    strength = strength?.takeIf { it.isNotBlank() },
    improvement = improvement?.takeIf { it.isNotBlank() },
    prompt = question,
    depth = depth,
)

private fun QuestionRating.defaultLabel() = when (this) {
    QuestionRating.GOOD -> "좋아요"
    QuestionRating.FAIR -> "괜찮아요"
    QuestionRating.NEEDS_WORK -> "보완해봐요"
}

private val NCS_LABELS = listOf(
    "ncs_communication" to "의사소통능력",
    "ncs_problem_solving" to "문제해결능력",
    "ncs_self_development" to "자기개발능력",
    "ncs_interpersonal" to "대인관계능력",
    "ncs_work_ethic" to "직업윤리",
)
