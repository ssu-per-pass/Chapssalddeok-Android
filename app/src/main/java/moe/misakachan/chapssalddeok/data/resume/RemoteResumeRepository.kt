package moe.misakachan.chapssalddeok.data.resume

import moe.misakachan.chapssalddeok.data.error.appResult
import moe.misakachan.chapssalddeok.data.remote.ServerApi
import moe.misakachan.chapssalddeok.domain.resume.ResumeDetail
import moe.misakachan.chapssalddeok.domain.resume.ResumeRepository
import moe.misakachan.chapssalddeok.domain.resume.ResumeSummary

class RemoteResumeRepository(private val api: ServerApi) : ResumeRepository {
    override suspend fun list(): Result<List<ResumeSummary>> = appResult { api.listResumes().map { it.toDomain() } }

    override suspend fun get(id: String): Result<ResumeDetail> = appResult { api.getResume(id).toDomain() }

    override suspend fun upload(fileName: String, pdf: ByteArray, jobRole: String?): Result<ResumeSummary> =
        appResult { api.uploadResume(fileName, pdf, jobRole).toDomain() }

    override suspend fun delete(id: String): Result<Unit> = appResult { api.deleteResume(id) }

    override suspend fun updateJobRole(id: String, jobRole: String?): Result<ResumeSummary> =
        appResult { api.updateResumeJobRole(id, jobRole).toDomain() }
}
