package moe.misakachan.chapssalddeok.presentation.history

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
import moe.misakachan.chapssalddeok.domain.report.Verdict
import moe.misakachan.chapssalddeok.presentation.report.FakeUsersRepo
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {
    private val zone = ZoneId.of("Asia/Seoul")

    private class Interviews(var history: Result<List<HistoryItem>>) : InterviewRepository {
        override suspend fun create(options: InterviewOptions): Result<InterviewSession> = error("unused")
        override suspend fun get(id: String): Result<InterviewSession> = error("unused")
        override suspend fun history(limit: Int) = history
        override suspend fun connect(sessionId: String): Result<LiveInterview> = error("unused")
    }

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    private fun item(id: String, status: SessionStatus, verdict: Verdict?, score: Int?, mode: InterviewMode = InterviewMode.MOCK, role: String? = "백엔드") =
        HistoryItem(id, Instant.parse("2026-11-10T10:20:00Z"), role, mode, status, verdict, null, score, emptyMap())

    @Test fun startsLoading() {
        assertTrue(HistoryViewModel(Interviews(Result.success(emptyList())), FakeUsersRepo(), zone).uiState.value.loading)
    }

    @Test fun mapsFinishedAndUnfinishedEntries() {
        val vm = HistoryViewModel(
            Interviews(Result.success(listOf(
                item("a", SessionStatus.FINISHED, Verdict.PASS, 77),
                item("b", SessionStatus.FINISHED, Verdict.FAIL, 41, InterviewMode.PHONE),
                item("c", SessionStatus.IN_PROGRESS, null, null, role = null),
            ))),
            FakeUsersRepo(), zone,
        )
        vm.refresh()
        val state = vm.uiState.value
        assertFalse(state.loading)
        assertNull(state.error)
        val (a, b, c) = state.entries
        assertEquals(HistoryEntry("a", "2026-11-10", "백엔드", 77, true, "모의면접", "오후 7:20", null, null, true), a)
        assertEquals(false, b.pass)
        assertEquals("전화면접", b.media)
        assertNull(c.overallScore)
        assertNull(c.pass)
        assertFalse(c.finished)
        assertEquals("직무 미지정", c.jobRole)
    }

    @Test fun emptyHistoryIsEmptyWithoutError() {
        val vm = HistoryViewModel(Interviews(Result.success(emptyList())), FakeUsersRepo(), zone)
        vm.refresh()
        assertTrue(vm.uiState.value.entries.isEmpty())
        assertNull(vm.uiState.value.error)
        assertFalse(vm.uiState.value.loading)
    }

    @Test fun failureKeepsEntriesAndRetryRecovers() {
        val repo = Interviews(Result.success(listOf(item("a", SessionStatus.FINISHED, Verdict.PASS, 77))))
        val vm = HistoryViewModel(repo, FakeUsersRepo(), zone)
        vm.refresh()
        repo.history = Result.failure(AppError.network())
        vm.refresh()
        assertEquals("인터넷 연결을 확인해 주세요.", vm.uiState.value.error)
        assertEquals(1, vm.uiState.value.entries.size)
        repo.history = Result.success(emptyList())
        vm.refresh()
        assertNull(vm.uiState.value.error)
        assertTrue(vm.uiState.value.entries.isEmpty())
    }
}
