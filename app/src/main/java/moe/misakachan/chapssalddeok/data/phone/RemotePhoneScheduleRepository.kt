package moe.misakachan.chapssalddeok.data.phone

import moe.misakachan.chapssalddeok.data.error.appResult
import moe.misakachan.chapssalddeok.data.remote.CreatePhoneScheduleRequest
import moe.misakachan.chapssalddeok.data.remote.ServerApi
import moe.misakachan.chapssalddeok.domain.phone.PhoneSchedule
import moe.misakachan.chapssalddeok.domain.phone.PhoneScheduleRepository
import moe.misakachan.chapssalddeok.domain.phone.ScheduleStatus
import java.time.Instant

class RemotePhoneScheduleRepository(private val api: ServerApi) : PhoneScheduleRepository {
    override suspend fun list(status: ScheduleStatus?): Result<List<PhoneSchedule>> =
        appResult { api.listSchedules(status?.toQuery()).map { it.toDomain() } }

    override suspend fun create(resumeId: String, jobRole: String?, scheduledAt: Instant): Result<PhoneSchedule> = appResult {
        api.createSchedule(CreatePhoneScheduleRequest(resumeId, jobRole?.takeIf { it.isNotBlank() }, scheduledAt.toString())).toDomain()
    }

    override suspend fun cancel(id: String): Result<Unit> = appResult { api.deleteSchedule(id) }
}
