package moe.misakachan.chapssalddeok.domain.phone

import kotlinx.coroutines.runBlocking
import moe.misakachan.chapssalddeok.domain.error.AppError
import moe.misakachan.chapssalddeok.presentation.phone.FakeAlarms
import moe.misakachan.chapssalddeok.presentation.phone.FakePhones
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class PhoneScheduleSyncTest {
    private val now = Instant.parse("2026-11-20T00:00:00Z")
    private val phones = FakePhones()
    private val alarms = FakeAlarms()
    private val sync = PhoneScheduleSync(phones, alarms) { now }

    private fun schedule(id: String, at: String, status: ScheduleStatus = ScheduleStatus.SCHEDULED) =
        PhoneSchedule(id, "r1", "백엔드", Instant.parse(at), status, null)

    @Test fun addsNewAndCancelsStaleAlarms() = runBlocking {
        alarms.schedule("stale", Instant.parse("2026-11-25T00:00:00Z"))
        alarms.schedule("keep", Instant.parse("2026-11-21T00:00:00Z"))
        phones.schedules = Result.success(listOf(
            schedule("keep", "2026-11-21T00:00:00Z"),
            schedule("new", "2026-11-22T00:00:00Z"),
        ))
        assertTrue(sync.sync().isSuccess)
        assertEquals(ScheduleStatus.SCHEDULED, phones.lastStatus)
        assertEquals(
            mapOf("keep" to Instant.parse("2026-11-21T00:00:00Z"), "new" to Instant.parse("2026-11-22T00:00:00Z")),
            alarms.times,
        )
    }

    @Test fun movedScheduleGetsNewTime() {
        alarms.schedule("a", Instant.parse("2026-11-21T00:00:00Z"))
        sync.reconcile(listOf(schedule("a", "2026-11-23T00:00:00Z")))
        assertEquals(Instant.parse("2026-11-23T00:00:00Z"), alarms.times["a"])
    }

    @Test fun pastAndStartedSchedulesGetNoAlarm() {
        alarms.schedule("past", Instant.parse("2026-11-19T00:00:00Z"))
        sync.reconcile(listOf(
            schedule("past", "2026-11-19T00:00:00Z"),
            schedule("started", "2026-11-22T00:00:00Z", ScheduleStatus.STARTED),
        ))
        assertTrue(alarms.times.isEmpty())
    }

    @Test fun failureLeavesAlarmsUntouched() = runBlocking {
        alarms.schedule("a", Instant.parse("2026-11-21T00:00:00Z"))
        phones.schedules = Result.failure(AppError.network())
        assertTrue(sync.sync().isFailure)
        assertEquals(setOf("a"), alarms.times.keys)
    }

    @Test fun clearCancelsEverything() {
        alarms.schedule("a", Instant.parse("2026-11-21T00:00:00Z"))
        alarms.schedule("b", Instant.parse("2026-11-22T00:00:00Z"))
        sync.clear()
        assertTrue(alarms.times.isEmpty())
    }
}
