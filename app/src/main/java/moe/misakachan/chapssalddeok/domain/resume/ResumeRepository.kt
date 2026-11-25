package moe.misakachan.chapssalddeok.domain.resume

/** 이력서(PDF 텍스트 추출본) 관리. 실패는 [moe.misakachan.chapssalddeok.domain.error.AppError]. */
interface ResumeRepository {
    /** 최신순 목록. */
    suspend fun list(): Result<List<ResumeSummary>>

    suspend fun get(id: String): Result<ResumeDetail>

    /** PDF를 올린다. [jobRole]은 이 이력서로 지원하는 직무(선택). */
    suspend fun upload(fileName: String, pdf: ByteArray, jobRole: String? = null): Result<ResumeSummary>

    suspend fun delete(id: String): Result<Unit>

    /** 지원 직무를 바꾼다. null이나 빈 값이면 지운다. */
    suspend fun updateJobRole(id: String, jobRole: String?): Result<ResumeSummary>
}
