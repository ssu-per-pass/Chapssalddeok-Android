package moe.misakachan.chapssalddeok.presentation.phone

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import moe.misakachan.chapssalddeok.domain.error.AppError
import moe.misakachan.chapssalddeok.domain.interview.HistoryItem
import moe.misakachan.chapssalddeok.domain.interview.InterviewMode
import moe.misakachan.chapssalddeok.domain.interview.InterviewOptions
import moe.misakachan.chapssalddeok.domain.interview.InterviewRepository
import moe.misakachan.chapssalddeok.domain.interview.InterviewSession
import moe.misakachan.chapssalddeok.domain.interview.LiveInterview
import moe.misakachan.chapssalddeok.domain.interview.SessionStatus
import moe.misakachan.chapssalddeok.domain.phone.PhoneSchedule
import moe.misakachan.chapssalddeok.domain.phone.PhoneScheduleRepository
import moe.misakachan.chapssalddeok.domain.phone.PhoneScheduleSync
import moe.misakachan.chapssalddeok.domain.phone.ScheduleAlarms
import moe.misakachan.chapssalddeok.domain.phone.ScheduleStatus
import moe.misakachan.chapssalddeok.domain.user.ProfileUpdate
import moe.misakachan.chapssalddeok.domain.user.UserProfile
import moe.misakachan.chapssalddeok.domain.user.UserRepository
import moe.misakachan.chapssalddeok.presentation.interview.InterviewLaunchConfigs
import moe.misakachan.chapssalddeok.presentation.interview.InterviewStarter
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

internal class FakeAlarms : ScheduleAlarms {
    val times = linkedMapOf<String, Instant>()
    override fun schedule(id: String, at: Instant) { times[id] = at }
    override fun cancel(id: String) { times.remove(id) }
    override fun scheduledIds(): Set<String> = times.keys.toSet()
}

internal class FakePhones(var schedules: Result<List<PhoneSchedule>> = Result.success(emptyList())) : PhoneScheduleRepository {
    var createResult: Result<PhoneSchedule>? = null
    var cancelResult: Result<Unit> = Result.success(Unit)
    var lastStatus: ScheduleStatus? = null
    val created = mutableListOf<Triple<String, String?, Instant>>()
    val cancelled = mutableListOf<String>()

    override suspend fun list(status: ScheduleStatus?): Result<List<PhoneSchedule>> {
        lastStatus = status
        return schedules
    }

    override suspend fun create(resumeId: String, jobRole: String?, scheduledAt: Instant): Result<PhoneSchedule> {
        created += Triple(resumeId, jobRole, scheduledAt)
        return createResult ?: Result.success(PhoneSchedule("new", resumeId, jobRole, scheduledAt, ScheduleStatus.SCHEDULED, null))
    }

    override suspend fun cancel(id: String): Result<Unit> {
        cancelled += id
        return cancelResult
    }
}

private class RecordingInterviews(var created: Result<InterviewSession>) : InterviewRepository {
    var lastOptions: InterviewOptions? = null
    override suspend fun create(options: InterviewOptions): Result<InterviewSession> {
        lastOptions = options
        return created
    }
    override suspend fun get(id: String): Result<InterviewSession> = error("unused")
    override suspend fun history(limit: Int): Result<List<HistoryItem>> = error("unused")
    override suspend fun connect(sessionId: String): Result<LiveInterview> = error("unused")
}

private class PhoneUsers : UserRepository {
    override val profile = MutableStateFlow<UserProfile?>(UserProfile("u1", "a@b.com", "민지", "백엔드", null, null))
    override suspend fun me() = Result.success(profile.value!!)
    override suspend fun updateProfile(update: ProfileUpdate) = Result.success(profile.value!!)
}

@OptIn(ExperimentalCoroutinesApi::class)
class PhoneScheduleViewModelTest {
    private val zone = ZoneId.of("Asia/Seoul")
    private val now = Instant.parse("2026-11-20T00:00:00Z") // 서울 09:00
    private val phones = FakePhones()
    private val alarms = FakeAlarms()
    private val interviews = RecordingInterviews(
        Result.success(InterviewSession("sess1", SessionStatus.CREATED, "r1", "백엔드", InterviewMode.PHONE, true)),
    )
    private val configs = InterviewLaunchConfigs()

    private fun schedule(id: String, at: String, status: ScheduleStatus = ScheduleStatus.SCHEDULED, role: String? = "백엔드") =
        PhoneSchedule(id, "r1", role, Instant.parse(at), status, null)

    private fun vm() = PhoneScheduleViewModel(
        phones, PhoneScheduleSync(phones, alarms) { now }, alarms,
        PhoneInterviewLauncher(phones, InterviewStarter(interviews, configs)), PhoneUsers(), zone, { now },
    )

    private fun local(minutesFromNow: Long) = LocalDateTime.ofInstant(now.plusSeconds(minutesFromNow * 60), zone)

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun refreshMapsScheduledSortedInLocalTimeAndSyncsAlarms() {
        phones.schedules = Result.success(listOf(
            schedule("b", "2026-11-22T10:30:00Z", role = null), // 서울 19:30
            schedule("a", "2026-11-21T10:00:00Z"), // 서울 19:00
            schedule("done", "2026-11-21T11:00:00Z", ScheduleStatus.STARTED),
        ))
        val vm = vm()
        vm.refresh()
        val state = vm.uiState.value
        assertEquals(ScheduleStatus.SCHEDULED, phones.lastStatus)
        assertFalse(state.loading)
        assertNull(state.error)
        assertEquals("민지", state.userName)
        assertEquals("백엔드", state.defaultRole)
        assertEquals(
            listOf(PhoneScheduleItem("a", "11월 21일 오후 7:00", "백엔드"), PhoneScheduleItem("b", "11월 22일 오후 7:30", "직무 미지정")),
            state.schedules,
        )
        assertEquals(setOf("a", "b"), alarms.times.keys)
    }

    @Test fun emptyListIsNotAnError() {
        val vm = vm()
        vm.refresh()
        assertTrue(vm.uiState.value.schedules.isEmpty())
        assertNull(vm.uiState.value.error)
        assertTrue(vm.uiState.value.showEmpty)
    }

    @Test fun refreshFailureKeepsListAndShowsMessage() {
        phones.schedules = Result.success(listOf(schedule("a", "2026-11-21T10:00:00Z")))
        val vm = vm()
        vm.refresh()
        phones.schedules = Result.failure(AppError.network())
        vm.refresh()
        assertEquals(1, vm.uiState.value.schedules.size)
        assertEquals("인터넷 연결을 확인해 주세요.", vm.uiState.value.error)
        assertFalse(vm.uiState.value.loading)
        assertFalse(vm.uiState.value.showEmpty)
    }

    @Test fun createRegistersAlarmAndAddsItem() {
        val vm = vm()
        vm.refresh()
        vm.create("r1", " 백엔드 ", local(120))
        assertEquals(listOf(Triple("r1", "백엔드", now.plusSeconds(7200))), phones.created)
        assertEquals(mapOf("new" to now.plusSeconds(7200)), alarms.times)
        assertEquals(listOf("new"), vm.uiState.value.schedules.map { it.id })
        assertTrue(vm.uiState.value.booked)
        assertFalse(vm.uiState.value.saving)
        vm.onBookedHandled()
        assertFalse(vm.uiState.value.booked)
    }

    @Test fun blankRoleIsSentAsNull() {
        val vm = vm()
        vm.create("r1", "  ", local(120))
        assertNull(phones.created.single().second)
    }

    @Test fun createRequiresResume() {
        val vm = vm()
        vm.create(null, "백엔드", local(120))
        assertEquals(PhoneScheduleViewModel.RESUME_MESSAGE, vm.uiState.value.bookingError)
        assertTrue(phones.created.isEmpty())
    }

    @Test fun createRejectsTimesOutsideRange() {
        val vm = vm()
        vm.create("r1", "백엔드", local(0))
        assertEquals(PhoneScheduleViewModel.TIME_MESSAGE, vm.uiState.value.bookingError)
        vm.create("r1", "백엔드", local(30 * 24 * 60 + 1))
        assertEquals(PhoneScheduleViewModel.TIME_MESSAGE, vm.uiState.value.bookingError)
        assertTrue(phones.created.isEmpty())
        assertTrue(alarms.times.isEmpty())
        vm.create("r1", "백엔드", local(1)) // 경계: 정확히 1분 뒤는 가능
        assertEquals(1, phones.created.size)
    }

    @Test fun createRejectsLongRole() {
        val vm = vm()
        vm.create("r1", "가".repeat(101), local(120))
        assertEquals(PhoneScheduleViewModel.ROLE_MESSAGE, vm.uiState.value.bookingError)
    }

    @Test fun createBlockedAtMax() {
        phones.schedules = Result.success((1..10).map { schedule("s$it", "2026-11-2${it % 10}T10:00:00Z") })
        val vm = vm()
        vm.refresh()
        assertFalse(vm.uiState.value.canAdd)
        vm.create("r1", "백엔드", local(120))
        assertEquals(PhoneScheduleViewModel.LIMIT_MESSAGE, vm.uiState.value.bookingError)
        assertTrue(phones.created.isEmpty())
    }

    @Test fun createServerErrorIsSurfacedWithoutAlarm() {
        phones.createResult = Result.failure(AppError.fromCode("schedule_limit_reached"))
        val vm = vm()
        vm.create("r1", "백엔드", local(120))
        assertEquals("대기 중인 예약은 10개까지 만들 수 있어요.", vm.uiState.value.bookingError)
        assertTrue(alarms.times.isEmpty())
        assertFalse(vm.uiState.value.booked)
        assertFalse(vm.uiState.value.saving)
    }

    @Test fun cancelRemovesItemAndAlarm() {
        phones.schedules = Result.success(listOf(schedule("a", "2026-11-21T10:00:00Z"), schedule("b", "2026-11-22T10:00:00Z")))
        val vm = vm()
        vm.refresh()
        vm.cancel(vm.uiState.value.schedules.first { it.id == "a" })
        assertEquals(listOf("a"), phones.cancelled)
        assertEquals(listOf("b"), vm.uiState.value.schedules.map { it.id })
        assertEquals(setOf("b"), alarms.times.keys)
        assertNull(vm.uiState.value.cancellingId)
    }

    @Test fun cancelFailureKeepsItemAndAlarm() {
        phones.schedules = Result.success(listOf(schedule("a", "2026-11-21T10:00:00Z")))
        phones.cancelResult = Result.failure(AppError.network())
        val vm = vm()
        vm.refresh()
        vm.cancel(vm.uiState.value.schedules.first())
        assertEquals(1, vm.uiState.value.schedules.size)
        assertEquals(setOf("a"), alarms.times.keys)
        assertEquals("인터넷 연결을 확인해 주세요.", vm.uiState.value.error)
        assertNull(vm.uiState.value.cancellingId)
    }

    @Test fun cancelNotFoundCountsAsGone() {
        phones.schedules = Result.success(listOf(schedule("a", "2026-11-21T10:00:00Z")))
        phones.cancelResult = Result.failure(AppError.fromCode("not_found"))
        val vm = vm()
        vm.refresh()
        vm.cancel(vm.uiState.value.schedules.first())
        assertTrue(vm.uiState.value.schedules.isEmpty())
        assertTrue(alarms.times.isEmpty())
    }

    // ---- 알림에서 시작 ----

    @Test fun startFromAlarmCreatesPhoneInterviewWithScheduleId() {
        phones.schedules = Result.success(listOf(PhoneSchedule("a", "r9", "백엔드", Instant.parse("2026-11-21T10:00:00Z"), ScheduleStatus.SCHEDULED, null)))
        val vm = vm()
        vm.refresh()
        vm.startFromAlarm("a")
        val options = interviews.lastOptions!!
        assertEquals(InterviewMode.PHONE, options.mode)
        assertEquals("a", options.scheduleId)
        assertEquals("r9", options.resumeId)
        assertEquals("백엔드", options.jobRole)
        assertEquals("sess1", vm.uiState.value.startedSessionId)
        assertFalse(vm.uiState.value.starting)
        assertTrue(alarms.times.isEmpty())
        // 실전·음성 전용으로 열린다.
        val config = configs.get("sess1")!!
        assertFalse(config.practice)
        assertFalse(config.video)
        vm.onStartedHandled()
        assertNull(vm.uiState.value.startedSessionId)
    }

    @Test fun startFromAlarmShowsServerRejection() {
        phones.schedules = Result.success(listOf(schedule("a", "2026-11-21T10:00:00Z")))
        interviews.created = Result.failure(AppError.fromCode("schedule_not_available"))
        alarms.schedule("a", now.plusSeconds(60))
        val vm = vm()
        vm.startFromAlarm("a")
        assertEquals("이미 시작되었거나 사용할 수 없는 예약이에요.", vm.uiState.value.error)
        assertNull(vm.uiState.value.startedSessionId)
        assertTrue(alarms.times.isEmpty())
    }

    @Test fun startFromAlarmWithUnknownScheduleFails() {
        val vm = vm()
        vm.startFromAlarm("gone")
        assertEquals("이미 시작되었거나 사용할 수 없는 예약이에요.", vm.uiState.value.error)
        assertNull(interviews.lastOptions)
    }
}
