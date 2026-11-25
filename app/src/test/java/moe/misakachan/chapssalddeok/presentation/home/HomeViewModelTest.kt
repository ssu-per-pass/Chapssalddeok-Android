package moe.misakachan.chapssalddeok.presentation.home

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
import moe.misakachan.chapssalddeok.domain.phone.ScheduleStatus
import moe.misakachan.chapssalddeok.domain.report.Verdict
import moe.misakachan.chapssalddeok.domain.resume.ResumeDetail
import moe.misakachan.chapssalddeok.domain.resume.ResumeRepository
import moe.misakachan.chapssalddeok.domain.resume.ResumeSummary
import moe.misakachan.chapssalddeok.domain.user.ProfileUpdate
import moe.misakachan.chapssalddeok.domain.user.UserProfile
import moe.misakachan.chapssalddeok.domain.user.UserRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val now = Instant.parse("2026-11-25T03:00:00Z") // 서울 12:00
    private val zone = ZoneId.of("Asia/Seoul")
    private val profile = UserProfile("u1", "a@b.com", "민지", null, null, null)

    private class FakeUsers(var me: Result<UserProfile>) : UserRepository {
        override val profile = MutableStateFlow<UserProfile?>(null)
        override suspend fun me() = me.also { r -> r.onSuccess { profile.value = it } }
        override suspend fun updateProfile(update: ProfileUpdate) = me
    }

    private class FakeResumes(var list: Result<List<ResumeSummary>>) : ResumeRepository {
        override suspend fun list() = list
        override suspend fun get(id: String): Result<ResumeDetail> = error("unused")
        override suspend fun upload(fileName: String, pdf: ByteArray, jobRole: String?): Result<ResumeSummary> = error("unused")
        override suspend fun delete(id: String): Result<Unit> = error("unused")
        override suspend fun updateJobRole(id: String, jobRole: String?): Result<ResumeSummary> = error("unused")
    }

    private class FakeInterviews(var history: Result<List<HistoryItem>>) : InterviewRepository {
        override suspend fun create(options: InterviewOptions): Result<InterviewSession> = error("unused")
        override suspend fun get(id: String): Result<InterviewSession> = error("unused")
        override suspend fun history(limit: Int) = history
        override suspend fun connect(sessionId: String): Result<LiveInterview> = error("unused")
    }

    private class FakePhones(var list: Result<List<PhoneSchedule>>) : PhoneScheduleRepository {
        var requested: ScheduleStatus? = null
        override suspend fun list(status: ScheduleStatus?) = list.also { requested = status }
        override suspend fun create(resumeId: String, jobRole: String?, scheduledAt: Instant): Result<PhoneSchedule> = error("unused")
        override suspend fun cancel(id: String): Result<Unit> = error("unused")
    }

    private val resume = ResumeSummary("r1", "cv.pdf", 100, Instant.parse("2026-11-17T01:00:00Z"), "백엔드")

    private fun item(id: String, status: SessionStatus, score: Int?, metrics: Map<String, Double> = emptyMap()) =
        HistoryItem(id, Instant.parse("2026-11-10T10:20:00Z"), "백엔드", InterviewMode.MOCK, status, score?.let { Verdict.PASS }, null, score, metrics)

    private fun schedule(at: String) = PhoneSchedule("p1", "r1", "백엔드", Instant.parse(at), ScheduleStatus.SCHEDULED, null)

    private fun vm(
        users: UserRepository = FakeUsers(Result.success(profile)),
        resumes: Result<List<ResumeSummary>> = Result.success(listOf(resume)),
        history: Result<List<HistoryItem>> = Result.success(
            listOf(item("s1", SessionStatus.FINISHED, 77, mapOf("score_content" to 80.4, "score_speech" to 70.5))),
        ),
        phones: FakePhones = FakePhones(Result.success(listOf(schedule("2026-11-26T10:00:00Z")))),
    ) = HomeViewModel(users, FakeResumes(resumes), FakeInterviews(history), phones, zone) { now }

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun startsLoadingBeforeRefresh() {
        assertTrue(vm().uiState.value.loading)
    }

    @Test fun refreshCombinesAllSources() {
        val phones = FakePhones(Result.success(listOf(schedule("2026-11-26T10:00:00Z"))))
        val vm = vm(phones = phones)
        vm.refresh()
        val state = vm.uiState.value
        assertFalse(state.loading)
        assertNull(state.error)
        assertEquals("민지", state.userName)
        assertEquals(HomeResume("cv.pdf", "11.17 등록", listOf("백엔드"), "이 이력서의 프로젝트와 경험으로 질문해요."), state.resume)
        assertEquals("11.10 · 백엔드 · 77점", state.practice?.subtitle)
        assertEquals("s1", state.practice?.sessionId)
        assertEquals(listOf("종합 점수" to "77", "내용" to "80", "전달력" to "71"), state.practice?.metrics?.map { it.label to it.value })
        assertEquals(HomeCall("11월", "26", "내일 오후 7:00", "백엔드 · 전화면접"), state.nextCall)
        assertEquals(ScheduleStatus.SCHEDULED, phones.requested)
    }

    @Test fun usesLatestFinishedInterviewOnly() {
        val vm = vm(history = Result.success(listOf(item("s3", SessionStatus.IN_PROGRESS, null), item("s2", SessionStatus.FINISHED, 52))))
        vm.refresh()
        assertEquals("s2", vm.uiState.value.practice?.sessionId)
    }

    @Test fun emptySourcesLeaveCardsNull() {
        val vm = vm(resumes = Result.success(emptyList()), history = Result.success(emptyList()), phones = FakePhones(Result.success(emptyList())))
        vm.refresh()
        val state = vm.uiState.value
        assertNull(state.resume)
        assertNull(state.practice)
        assertNull(state.nextCall)
        assertNull(state.error)
        assertFalse(state.loading)
    }

    @Test fun interviewWithoutReportHasNoMetrics() {
        val vm = vm(history = Result.success(listOf(item("s1", SessionStatus.FINISHED, null))))
        vm.refresh()
        assertEquals(emptyList<HomeMetric>(), vm.uiState.value.practice?.metrics)
        assertEquals("11.10 · 백엔드", vm.uiState.value.practice?.subtitle)
    }

    @Test fun partialFailureKeepsOtherCardsAndShowsMessage() {
        val vm = vm(resumes = Result.failure(AppError.network()))
        vm.refresh()
        val state = vm.uiState.value
        assertEquals("인터넷 연결을 확인해 주세요.", state.error)
        assertNull(state.resume)
        assertNotNull(state.practice)
        assertNotNull(state.nextCall)
        assertFalse(state.loading)
    }

    @Test fun failedRefreshKeepsPreviousContentAndRetrySucceeds() {
        val resumes = FakeResumes(Result.success(listOf(resume)))
        val vm = HomeViewModel(
            FakeUsers(Result.success(profile)), resumes, FakeInterviews(Result.success(emptyList())),
            FakePhones(Result.success(emptyList())), zone,
        ) { now }
        vm.refresh()
        resumes.list = Result.failure(IllegalStateException("boom"))
        vm.refresh()
        assertEquals(AppError.UNKNOWN_MESSAGE, vm.uiState.value.error)
        assertNotNull(vm.uiState.value.resume)
        resumes.list = Result.success(emptyList())
        vm.refresh()
        assertNull(vm.uiState.value.error)
        assertNull(vm.uiState.value.resume)
    }

    @Test fun userNameFollowsProfileFlow() {
        val users = FakeUsers(Result.success(profile))
        val vm = vm(users = users)
        users.profile.value = profile.copy(displayName = "지수")
        assertEquals("지수", vm.uiState.value.userName)
        users.profile.value = null
        assertEquals("", vm.uiState.value.userName)
    }
}
