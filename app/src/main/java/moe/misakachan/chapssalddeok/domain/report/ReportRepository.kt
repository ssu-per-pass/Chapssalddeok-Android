package moe.misakachan.chapssalddeok.domain.report

/** 면접 리포트. 실패는 [moe.misakachan.chapssalddeok.domain.error.AppError]. */
interface ReportRepository {
    /**
     * 끝난 면접의 리포트를 만든다. 이미 있으면 같은 리포트를 돌려주므로 다시 불러도 안전하다.
     * [partial]이면 AI 내용 평가 없이 말하기·태도 점수만으로 만든다(`ai_unavailable`일 때의 대안).
     */
    suspend fun createOrGet(sessionId: String, partial: Boolean = false): Result<InterviewReport>

    /** 만들어 둔 리포트. 없으면 `report_not_found`(NOT_FOUND). */
    suspend fun get(sessionId: String): Result<InterviewReport>
}
