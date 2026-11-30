package moe.misakachan.chapssalddeok.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/*
 * 서버(Chapssalddeok-Backend)의 docs/api.md 계약을 그대로 옮긴 모델. 서버가 필드를 더해도 깨지지 않도록
 * Json은 ignoreUnknownKeys로 읽고, 없을 수 있는 값은 nullable로 둔다.
 */

@Serializable
data class ApiError(val code: String, val message: String)

@Serializable
data class UserDto(
    val id: String,
    val email: String? = null,
    val displayName: String? = null,
    val jobRole: String? = null,
    val careerLevel: String? = null,
    val jobStatus: String? = null,
)

/** `PATCH /api/v1/me` 본문. null인 필드는 보내지 않아 서버 값이 그대로 남고, 빈 문자열은 값을 지운다. */
@Serializable
data class UpdateProfileRequest(
    val displayName: String? = null,
    val email: String? = null,
    val jobRole: String? = null,
    val careerLevel: String? = null,
    val jobStatus: String? = null,
)

@Serializable
data class ResumeSummaryDto(val id: String, val fileName: String, val textLength: Int, val createdAt: String, val jobRole: String? = null)

@Serializable
data class ResumeDetailDto(
    val id: String,
    val fileName: String,
    val textLength: Int,
    val createdAt: String,
    val text: String,
    val jobRole: String? = null,
)

/** `PATCH /api/v1/resumes/{id}` 본문. 빈 값이면 서버가 직무를 지운다. */
@Serializable
data class UpdateResumeJobRoleRequest(val jobRole: String)

/**
 * 면접 생성 본문. [resumeId]는 [questions]를 직접 줄 때만 생략할 수 있다.
 * null인 필드는 보내지 않아 서버 기본값(질문 5개, 꼬리질문 켬)을 쓴다.
 */
@Serializable
data class CreateInterviewRequest(
    val resumeId: String? = null,
    val jobRole: String? = null,
    val mode: String = InterviewMode.MOCK,
    val scheduleId: String? = null,
    /** 기본 질문 수 1~7. */
    val questionCount: Int? = null,
    /** false면 꼬리질문 없이 다음 기본 질문으로 넘어간다. */
    val followUp: Boolean? = null,
    /** 직접 정한 질문 1~7개(각 300자까지). 있으면 질문 생성을 건너뛴다. */
    val questions: List<String>? = null,
)

object InterviewMode {
    const val MOCK = "MOCK"
    const val PHONE = "PHONE"
}

@Serializable
data class InterviewSessionDto(
    val id: String,
    val status: String,
    val resumeId: String? = null,
    val jobRole: String? = null,
    val mode: String = InterviewMode.MOCK,
    val followUp: Boolean = true,
)

@Serializable
data class MetricDto(val value: Double, val unit: String? = null)

/** 리포트의 질문별 결과. 꼬리질문은 [depth]가 1~2. 평가가 없으면(`partial`) rating 계열은 null. */
@Serializable
data class ReportQuestionDto(
    val questionId: String,
    val number: Int,
    val depth: Int = 0,
    val question: String,
    val answer: String? = null,
    val durationMs: Int? = null,
    /** `GOOD` / `FAIR` / `NEEDS_WORK`. */
    val rating: String? = null,
    val ratingLabel: String? = null,
    val strength: String? = null,
    val improvement: String? = null,
)

@Serializable
data class ReportDto(
    val id: String,
    val sessionId: String,
    /** `PASS`(찹쌀떡) 또는 `FAIL`(미역국). */
    val verdict: String,
    val verdictLabel: String,
    val overallScore: Int,
    val summary: String? = null,
    val strengths: List<String> = emptyList(),
    val improvements: List<String> = emptyList(),
    /** 다음 면접에서 해 볼 한 가지 목표. 내용 평가가 없으면 null. */
    val nextGoal: String? = null,
    val contentEvaluated: Boolean = true,
    val questions: List<ReportQuestionDto> = emptyList(),
    val metrics: Map<String, MetricDto> = emptyMap(),
    val createdAt: String,
)

@Serializable
data class HistoryItemDto(
    val sessionId: String,
    val createdAt: String,
    val jobRole: String? = null,
    val mode: String,
    val status: String,
    val verdict: String? = null,
    val verdictLabel: String? = null,
    val overallScore: Int? = null,
    val metrics: Map<String, Double> = emptyMap(),
)

@Serializable
data class CreatePhoneScheduleRequest(val resumeId: String, val jobRole: String? = null, val scheduledAt: String)

@Serializable
data class PhoneScheduleDto(
    val id: String,
    val resumeId: String? = null,
    val jobRole: String? = null,
    val scheduledAt: String,
    val status: String,
    val sessionId: String? = null,
)

/** 서버가 면접 WebSocket으로 보내는 이벤트. `type` 필드로 구분한다. */
@Serializable
sealed interface ServerEvent {
    @Serializable @SerialName("question")
    data class Question(val questionId: String, val seq: Int, val depth: Int, val number: Int, val total: Int, val text: String, val lead: String? = null) : ServerEvent

    @Serializable @SerialName("filler")
    data class Filler(val text: String) : ServerEvent

    @Serializable @SerialName("transcript")
    data class Transcript(val questionId: String, val text: String) : ServerEvent

    @Serializable @SerialName("degraded")
    data class Degraded(val reason: String) : ServerEvent

    @Serializable @SerialName("finished")
    data object Finished : ServerEvent

    @Serializable @SerialName("error")
    data class Error(val code: String, val message: String) : ServerEvent
}

/** 앱이 면접 WebSocket으로 보내는 이벤트. 음성은 이벤트가 아니라 바이너리 프레임으로 보낸다. */
@Serializable
sealed interface ClientEvent {
    @Serializable @SerialName("answer.start")
    data class AnswerStart(val questionId: String) : ClientEvent

    @Serializable @SerialName("answer.end")
    data class AnswerEnd(val questionId: String, val durationMs: Int? = null) : ClientEvent

    /** 기기에서 계산한 지표(0.0~1.0 비율). */
    @Serializable @SerialName("metrics")
    data class Metrics(val questionId: String, val posture: Double? = null, val gazeFrontRatio: Double? = null) : ClientEvent

    @Serializable @SerialName("finish")
    data object Finish : ClientEvent
}
