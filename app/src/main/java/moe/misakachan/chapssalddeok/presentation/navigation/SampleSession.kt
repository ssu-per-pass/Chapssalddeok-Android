package moe.misakachan.chapssalddeok.presentation.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import java.time.LocalDateTime
import moe.misakachan.chapssalddeok.presentation.history.HistoryEntry
import moe.misakachan.chapssalddeok.presentation.resume.*
import moe.misakachan.chapssalddeok.presentation.phone.*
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

/** 리포트·기록·전화면접 예약 화면이 연동되기 전까지 쓰는 오프라인 샘플 상태. 회전에는 유지되고 프로세스가 죽으면 사라진다. */
class SampleSession : ViewModel() {
    var schedules by mutableStateOf(emptyList<PhoneScheduleItem>())
    var results by mutableStateOf(listOf(
        seedResult("s1", LocalDateTime.of(2026, 11, 10, 19, 20), 77, true),
        seedResult("s2", LocalDateTime.of(2026, 11, 8, 20, 10), 52, false),
    ))
        private set
    val latestResult: SampleInterviewResult get() = results.first()

    fun result(id: String): SampleInterviewResult? = results.firstOrNull { it.id == id }
}

private fun seedResult(id: String, time: LocalDateTime, score: Int, pass: Boolean) =
    SampleInterviewResult(id, time, "백엔드 개발자", sampleReportState.copy(
        pass = pass, overallScore = score,
        meta = "${time.toLocalDate()} · 백엔드 개발자 · 샘플 리포트",
    ))
