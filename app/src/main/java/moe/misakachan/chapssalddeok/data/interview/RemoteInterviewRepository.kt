package moe.misakachan.chapssalddeok.data.interview

import moe.misakachan.chapssalddeok.data.error.appResult
import moe.misakachan.chapssalddeok.data.remote.InterviewSocketClient
import moe.misakachan.chapssalddeok.data.remote.ServerApi
import moe.misakachan.chapssalddeok.domain.interview.HistoryItem
import moe.misakachan.chapssalddeok.domain.interview.InterviewOptions
import moe.misakachan.chapssalddeok.domain.interview.InterviewRepository
import moe.misakachan.chapssalddeok.domain.interview.InterviewSession
import moe.misakachan.chapssalddeok.domain.interview.LiveInterview

class RemoteInterviewRepository(
    private val api: ServerApi,
    private val socket: InterviewSocketClient,
) : InterviewRepository {
    override suspend fun create(options: InterviewOptions): Result<InterviewSession> =
        appResult { api.createInterview(options.toRequest()).toDomain() }

    override suspend fun get(id: String): Result<InterviewSession> = appResult { api.getInterview(id).toDomain() }

    override suspend fun history(limit: Int): Result<List<HistoryItem>> = appResult { api.history(limit).map { it.toDomain() } }

    override suspend fun connect(sessionId: String): Result<LiveInterview> = appResult { SocketLiveInterview(socket.connect(sessionId)) }
}
