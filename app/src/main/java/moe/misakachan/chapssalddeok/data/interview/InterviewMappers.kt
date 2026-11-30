package moe.misakachan.chapssalddeok.data.interview

import moe.misakachan.chapssalddeok.data.remote.CreateInterviewRequest
import moe.misakachan.chapssalddeok.data.remote.HistoryItemDto
import moe.misakachan.chapssalddeok.data.remote.InterviewSessionDto
import moe.misakachan.chapssalddeok.data.remote.ServerEvent
import moe.misakachan.chapssalddeok.data.remote.parseInstant
import moe.misakachan.chapssalddeok.data.report.toVerdict
import moe.misakachan.chapssalddeok.domain.error.AppError
import moe.misakachan.chapssalddeok.domain.interview.HistoryItem
import moe.misakachan.chapssalddeok.domain.interview.InterviewEvent
import moe.misakachan.chapssalddeok.domain.interview.InterviewMode
import moe.misakachan.chapssalddeok.domain.interview.InterviewOptions
import moe.misakachan.chapssalddeok.domain.interview.InterviewSession
import moe.misakachan.chapssalddeok.domain.interview.SessionStatus

internal fun String.toInterviewMode(): InterviewMode = InterviewMode.entries.firstOrNull { it.name == this } ?: InterviewMode.MOCK

internal fun String.toSessionStatus(): SessionStatus = when (this) {
    "created" -> SessionStatus.CREATED
    "in_progress" -> SessionStatus.IN_PROGRESS
    "finished" -> SessionStatus.FINISHED
    else -> SessionStatus.UNKNOWN
}

/** 비어 있는 직무는 보내지 않아 서버가 이력서에 저장된 직무를 쓰게 한다. */
internal fun InterviewOptions.toRequest() = CreateInterviewRequest(
    resumeId = resumeId,
    jobRole = jobRole?.takeIf { it.isNotBlank() },
    mode = mode.name,
    scheduleId = scheduleId,
    questionCount = questionCount,
    followUp = followUp,
    questions = questions,
)

internal fun InterviewSessionDto.toDomain() = InterviewSession(id, status.toSessionStatus(), resumeId, jobRole, mode.toInterviewMode(), followUp)

internal fun HistoryItemDto.toDomain() = HistoryItem(
    sessionId = sessionId,
    createdAt = parseInstant(createdAt),
    jobRole = jobRole,
    mode = mode.toInterviewMode(),
    status = status.toSessionStatus(),
    verdict = verdict?.toVerdict(),
    verdictLabel = verdictLabel,
    overallScore = overallScore,
    metrics = metrics,
)

internal fun ServerEvent.toDomain(): InterviewEvent = when (this) {
    is ServerEvent.Question -> InterviewEvent.Question(questionId, seq, depth, number, total, text, lead)
    is ServerEvent.Filler -> InterviewEvent.Filler(text)
    is ServerEvent.Transcript -> InterviewEvent.Transcript(questionId, text)
    is ServerEvent.Degraded -> InterviewEvent.Degraded(reason)
    ServerEvent.Finished -> InterviewEvent.Finished
    is ServerEvent.Error -> InterviewEvent.Failed(AppError.fromCode(code))
}
