package moe.misakachan.chapssalddeok.domain.resume

import java.time.Instant

/** 사용자당 올릴 수 있는 이력서 수(서버 제한). */
const val MAX_RESUMES = 5

data class ResumeSummary(
    val id: String,
    val fileName: String,
    val textLength: Int,
    val createdAt: Instant,
    val jobRole: String?,
)

/** 목록 정보에 PDF에서 추출한 텍스트를 더한 상세. */
data class ResumeDetail(val summary: ResumeSummary, val text: String)
