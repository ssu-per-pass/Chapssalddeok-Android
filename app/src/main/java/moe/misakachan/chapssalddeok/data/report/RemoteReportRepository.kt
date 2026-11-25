package moe.misakachan.chapssalddeok.data.report

import moe.misakachan.chapssalddeok.data.error.appResult
import moe.misakachan.chapssalddeok.data.remote.ServerApi
import moe.misakachan.chapssalddeok.domain.report.InterviewReport
import moe.misakachan.chapssalddeok.domain.report.ReportRepository

class RemoteReportRepository(private val api: ServerApi) : ReportRepository {
    override suspend fun createOrGet(sessionId: String, partial: Boolean): Result<InterviewReport> =
        appResult { api.createReport(sessionId, partial).toDomain() }

    override suspend fun get(sessionId: String): Result<InterviewReport> =
        appResult { api.getReport(sessionId).toDomain() }
}
