package moe.misakachan.chapssalddeok.presentation.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import java.time.LocalDateTime
import java.util.UUID
import moe.misakachan.chapssalddeok.presentation.history.HistoryEntry
import moe.misakachan.chapssalddeok.presentation.resume.*
import moe.misakachan.chapssalddeok.presentation.phone.*
import moe.misakachan.chapssalddeok.presentation.interview.*
import moe.misakachan.chapssalddeok.presentation.report.ReportUiState
import moe.misakachan.chapssalddeok.presentation.report.sampleReportState

/** A completed interview snapshot; subsequent setup edits never change it. */
data class SampleInterviewResult(
    val id: String,
    val completedAt: LocalDateTime,
    val jobRole: String,
    val report: ReportUiState,
    val media: String = "영상 면접",
    val duration: String = "10분 24초",
) {
    fun toHistoryEntry() = HistoryEntry(id, completedAt.toLocalDate().toString(), jobRole, report.overallScore, report.pass, media, completedAt.toLocalTime().format(java.time.format.DateTimeFormatter.ofPattern("a h:mm", java.util.Locale.KOREAN)), duration, report.questions.size)
}

/** Offline demo state retained during rotation, but not across process death. */
class SampleSession : ViewModel() {
    var resumes by mutableStateOf(listOf(ResumeItem("r1", "김건우_안드로이드_이력서.pdf", "11.17 등록")))
    var setup by mutableStateOf(InterviewSetupUiState(selectedResumeId = "r1", jobRole = "안드로이드 개발", userName = "건우",
        environment = EnvironmentCheck(cameraReady = true, micDetected = true, micLevel = .6f, notice = "샘플 환경입니다. 실제 녹음·촬영은 하지 않아요.")))
    var schedules by mutableStateOf(emptyList<PhoneScheduleItem>())
    var room by mutableStateOf(InterviewRoomUiState())
    var results by mutableStateOf(listOf(
        seedResult("s1", LocalDateTime.of(2026, 11, 10, 19, 20), 77, true),
        seedResult("s2", LocalDateTime.of(2026, 11, 8, 20, 10), 52, false),
    ))
        private set
    val latestResult: SampleInterviewResult get() = results.first()
    private var activeInterviewId: String? = null
    private var plannedQuestions = emptyList<String>()
    private var elapsedSeconds = 0
    private var answerSeconds = 0
    var finishedInterviewId by mutableStateOf<String?>(null)
        private set
    var notifications by mutableStateOf(true)
    var reportNotifications by mutableStateOf(true)
    var profileEmail by mutableStateOf("geonwoo@example.com")
    internal var jobProfile by mutableStateOf(moe.misakachan.chapssalddeok.presentation.account.JobProfile())
    var feedback by mutableStateOf(true)
    var userName by mutableStateOf("건우")
    val questions = listOf("간단히 자기소개를 해 주세요.", "가장 어려웠던 문제를 어떻게 해결했나요?", "팀원과 의견을 조율한 경험을 알려주세요.", "기술을 선택한 이유는 무엇인가요?", "입사 후 기여하고 싶은 점은 무엇인가요?", "실패에서 배운 점은 무엇인가요?", "마지막으로 하고 싶은 이야기를 들려주세요.")

    fun result(id: String): SampleInterviewResult? = results.firstOrNull { it.id == id }

    fun start(question: String? = null) {
        activeInterviewId = UUID.randomUUID().toString()
        finishedInterviewId = null
        plannedQuestions = questions.take(setup.length.questions).toMutableList().apply {
            if (setup.followUp) {
                add(1, "그 경험에서 본인이 직접 내린 결정은 무엇인가요?")
                add(2, "그 결정의 결과를 구체적인 수치나 사례로 설명해주세요.")
            }
        }
        if (question != null) plannedQuestions = listOf(question)
        elapsedSeconds = 0
        answerSeconds = 0
        room = InterviewRoomUiState(total = plannedQuestions.size, question = plannedQuestions.first(), phase = RoomPhase.ASKING,
            immersive = setup.showInterviewer, interviewerFace = setup.interviewerFace,
            category = "자기소개", hint = "내 이력서 기반 샘플 질문",
            jobRole = setup.jobRole, cameraOn = setup.media == InterviewMedia.VIDEO,
            pausable = setup.mode == InterviewModeOption.PRACTICE,
            modeLabel = if (setup.mode == InterviewModeOption.PRACTICE) "연습 모드" else "실전 모드",
            elapsedText = if (setup.mode == InterviewModeOption.PRACTICE) "00:00" else null,
            notice = "샘플 면접 · 실제 녹음 없음")
    }

    fun answer() {
        if (activeInterviewId == null || room.phase == RoomPhase.FINISHED) return
        if (room.number == room.total) {
            finish()
        } else {
            room = room.copy(number = room.number + 1, question = plannedQuestions[room.number], phase = RoomPhase.ASKING,
                category = if (plannedQuestions[room.number].startsWith("그 ")) "꼬리질문" else "프로젝트 경험", transcript = null)
        }
    }

    fun tick() {
        if (activeInterviewId == null || room.phase == RoomPhase.FINISHED) return
        elapsedSeconds++
        if (room.phase == RoomPhase.LISTENING) answerSeconds++
        fun time(seconds: Int) = "%02d:%02d".format(seconds / 60, seconds % 60)
        room = room.copy(elapsedText = room.elapsedText?.let { time(elapsedSeconds) }, answerElapsedText = time(answerSeconds))
    }

    fun beginAnswer() {
        answerSeconds = 0
        room = room.copy(phase = RoomPhase.LISTENING, answerElapsedText = "00:00")
    }

    /** Both the last answer and early finish save exactly once, before opening a report. */
    fun finish(completedAt: LocalDateTime = LocalDateTime.now(), endedEarly: Boolean = false) {
        val id = activeInterviewId ?: return
        val report = sampleReportState.copy(
            meta = "${completedAt.toLocalDate()} · ${room.jobRole} · ${room.total}문항 · 샘플 면접",
            speechMetrics = sampleReportState.speechMetrics.filter { room.cameraOn || it.first !in listOf("정면 응시", "자세 안정") },
            questions = plannedQuestions.mapIndexed { index, title ->
                moe.misakachan.chapssalddeok.presentation.report.ReportQuestion(index + 1, title, if(index % 2 == 0) "좋아요" else "보완해봐요",
                    answerQuote = "제 역할과 실행, 결과를 중심으로 설명했습니다.",
                    strength = "경험을 바탕으로 답했어요.", improvement = "직접 내린 결정과 구체적인 결과를 덧붙여보세요.")
            },
        )
        results = listOf(SampleInterviewResult(id, completedAt, room.jobRole, report, if(room.cameraOn) "영상 면접" else "음성 면접", "${elapsedSeconds / 60}분 ${elapsedSeconds % 60}초")) + results
        finishedInterviewId = id
        activeInterviewId = null
        room = room.copy(phase = RoomPhase.FINISHED, endedEarly = endedEarly, transcript = "샘플 답변: 제 역할과 실행, 결과를 중심으로 설명했습니다.")
    }
}

private fun seedResult(id: String, time: LocalDateTime, score: Int, pass: Boolean) =
    SampleInterviewResult(id, time, "백엔드 개발자", sampleReportState.copy(
        pass = pass, overallScore = score,
        meta = "${time.toLocalDate()} · 백엔드 개발자 · 샘플 리포트",
    ))
