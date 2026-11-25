package moe.misakachan.chapssalddeok.domain.interview

import moe.misakachan.chapssalddeok.domain.report.Verdict
import java.time.Instant

enum class InterviewMode { MOCK, PHONE }

/** 서버가 모르는 값을 보내도 앱이 깨지지 않도록 [UNKNOWN]을 둔다. */
enum class SessionStatus { CREATED, IN_PROGRESS, FINISHED, UNKNOWN }

/**
 * 면접 만들기 옵션. null인 필드는 서버 기본값을 쓴다(질문 5개, 꼬리질문 켬, 직무는 이력서의 직무).
 * [questions]를 주면 질문 생성을 건너뛰며, 이때만 [resumeId]를 생략할 수 있다.
 */
data class InterviewOptions(
    val resumeId: String? = null,
    val jobRole: String? = null,
    val mode: InterviewMode = InterviewMode.MOCK,
    /** 기본 질문 수 1~7. */
    val questionCount: Int? = null,
    val followUp: Boolean? = null,
    /** 직접 정한 질문 1~7개(각 300자까지). */
    val questions: List<String>? = null,
    /** 전화 면접 예약으로 시작할 때. */
    val scheduleId: String? = null,
)

data class InterviewSession(
    val id: String,
    val status: SessionStatus,
    val resumeId: String?,
    val jobRole: String?,
    val mode: InterviewMode,
    val followUp: Boolean,
)

/** 면접 기록 한 줄. 리포트가 없으면 [verdict]·[overallScore]는 null. [metrics]는 리포트 지표 키별 값. */
data class HistoryItem(
    val sessionId: String,
    val createdAt: Instant,
    val jobRole: String?,
    val mode: InterviewMode,
    val status: SessionStatus,
    val verdict: Verdict?,
    val verdictLabel: String?,
    val overallScore: Int?,
    val metrics: Map<String, Double>,
)
