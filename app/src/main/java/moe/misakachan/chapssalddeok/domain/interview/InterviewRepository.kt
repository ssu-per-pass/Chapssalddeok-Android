package moe.misakachan.chapssalddeok.domain.interview

/** 면접 만들기·조회·진행. 실패는 [moe.misakachan.chapssalddeok.domain.error.AppError]. */
interface InterviewRepository {
    suspend fun create(options: InterviewOptions): Result<InterviewSession>

    suspend fun get(id: String): Result<InterviewSession>

    /** 최신순 면접 기록. [limit]은 1~100. */
    suspend fun history(limit: Int = 30): Result<List<HistoryItem>>

    /** 면접 WebSocket에 연결한다. 같은 면접에 다시 연결하면 서버가 이어서 진행한다. */
    suspend fun connect(sessionId: String): Result<LiveInterview>
}
