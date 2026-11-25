package moe.misakachan.chapssalddeok.presentation.report

import kotlinx.coroutines.flow.MutableStateFlow
import moe.misakachan.chapssalddeok.domain.interview.HistoryItem
import moe.misakachan.chapssalddeok.domain.interview.InterviewMode
import moe.misakachan.chapssalddeok.domain.interview.InterviewOptions
import moe.misakachan.chapssalddeok.domain.interview.InterviewRepository
import moe.misakachan.chapssalddeok.domain.interview.InterviewSession
import moe.misakachan.chapssalddeok.domain.interview.LiveInterview
import moe.misakachan.chapssalddeok.domain.interview.SessionStatus
import moe.misakachan.chapssalddeok.domain.report.InterviewReport
import moe.misakachan.chapssalddeok.domain.report.QuestionFeedback
import moe.misakachan.chapssalddeok.domain.report.QuestionRating
import moe.misakachan.chapssalddeok.domain.report.ReportMetric
import moe.misakachan.chapssalddeok.domain.report.ReportRepository
import moe.misakachan.chapssalddeok.domain.report.Verdict
import moe.misakachan.chapssalddeok.domain.settings.SettingsRepository
import moe.misakachan.chapssalddeok.domain.user.ProfileUpdate
import moe.misakachan.chapssalddeok.domain.user.UserProfile
import moe.misakachan.chapssalddeok.domain.user.UserRepository
import java.time.Instant

internal fun question(number: Int, depth: Int = 0, rated: Boolean = true, answer: String? = "답변 $number", durationMs: Int? = 60_000) = QuestionFeedback(
    "q$number$depth", number, depth, "질문 $number", answer, durationMs,
    if (rated) QuestionRating.NEEDS_WORK else null, if (rated) "보완해봐요" else null,
    if (rated) "잘함" else null, if (rated) "더 구체적으로" else null,
)

internal fun report(
    contentEvaluated: Boolean = true,
    metrics: Map<String, ReportMetric> = emptyMap(),
    questions: List<QuestionFeedback> = listOf(question(1)),
    summary: String? = "총평",
    nextGoal: String? = "다음 목표",
    pass: Boolean = true,
) = InterviewReport(
    "r1", "s1", if (pass) Verdict.PASS else Verdict.FAIL, if (pass) "찹쌀떡" else "미역국", if (pass) 77 else 41,
    summary, listOf("강점"), listOf("개선"), nextGoal, contentEvaluated, questions, metrics, Instant.parse("2026-11-10T10:20:00Z"),
)

internal class FakeReports(
    var get: Result<InterviewReport>,
    var create: Result<InterviewReport> = get,
) : ReportRepository {
    val calls = mutableListOf<String>()
    override suspend fun createOrGet(sessionId: String, partial: Boolean) = create.also { calls += "create:$partial" }
    override suspend fun get(sessionId: String) = get.also { calls += "get" }
}

internal class FakeSessionInterviews(var jobRole: String? = "백엔드") : InterviewRepository {
    override suspend fun create(options: InterviewOptions): Result<InterviewSession> = error("unused")
    override suspend fun get(id: String) =
        Result.success(InterviewSession(id, SessionStatus.FINISHED, "r1", jobRole, InterviewMode.MOCK, true))
    override suspend fun history(limit: Int) = Result.success(emptyList<HistoryItem>())
    override suspend fun connect(sessionId: String): Result<LiveInterview> = error("unused")
}

internal class FakeUsersRepo : UserRepository {
    override val profile = MutableStateFlow<UserProfile?>(null)
    override suspend fun me(): Result<UserProfile> = error("unused")
    override suspend fun updateProfile(update: ProfileUpdate): Result<UserProfile> = error("unused")
}

internal class FakeSettingsRepo(feedback: Boolean = true) : SettingsRepository {
    override val scheduleAlerts = MutableStateFlow(true)
    override val reportAlerts = MutableStateFlow(true)
    override val feedbackVisible = MutableStateFlow(feedback)
    override fun setScheduleAlerts(enabled: Boolean) {}
    override fun setReportAlerts(enabled: Boolean) {}
    override fun setFeedbackVisible(enabled: Boolean) {}
}
