package moe.misakachan.chapssalddeok.presentation.report

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import moe.misakachan.chapssalddeok.domain.error.AppError
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class ReportViewModelTest {
    private val zone = ZoneId.of("Asia/Seoul")

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    private fun vm(reports: FakeReports, feedback: Boolean = true) =
        ReportViewModel("s1", reports, FakeSessionInterviews(), FakeUsersRepo(), FakeSettingsRepo(feedback), zone)

    @Test fun existingReportIsReadWithoutCreating() {
        val reports = FakeReports(Result.success(report()))
        val state = vm(reports).uiState.value
        assertEquals(listOf("get"), reports.calls)
        assertEquals(ReportPhase.Summary, state.phase)
        assertEquals("2026.11.10 · 백엔드 · 1문항", state.meta)
        assertNull(state.error)
    }

    @Test fun notFoundFallsBackToCreate() {
        val reports = FakeReports(Result.failure(AppError.fromCode("report_not_found")), Result.success(report()))
        val state = vm(reports).uiState.value
        assertEquals(listOf("get", "create:false"), reports.calls)
        assertEquals(ReportPhase.Summary, state.phase)
        assertEquals(77, state.overallScore)
    }

    @Test fun networkFailureShowsErrorAndRetryReloads() {
        val reports = FakeReports(Result.failure(AppError.network()))
        val vm = vm(reports)
        var state = vm.uiState.value
        assertEquals(ReportPhase.Loading, state.phase)
        assertEquals("인터넷 연결을 확인해 주세요.", state.error)
        assertFalse(state.canSkipEvaluation)
        assertFalse(state.loadingSkeleton)
        reports.get = Result.success(report())
        vm.load()
        state = vm.uiState.value
        assertEquals(ReportPhase.Summary, state.phase)
        assertNull(state.error)
    }

    @Test fun aiFailureOffersPartialAndPartialCreatesWithoutEvaluation() {
        val ai = AppError.fromCode("ai_unavailable")
        val reports = FakeReports(Result.failure(AppError.fromCode("report_not_found")), Result.failure(ai))
        val vm = vm(reports)
        assertEquals(ai.message, vm.uiState.value.error)
        assertTrue(vm.uiState.value.canSkipEvaluation)
        reports.create = Result.success(report(contentEvaluated = false, summary = null, nextGoal = null))
        vm.viewWithoutEvaluation()
        val state = vm.uiState.value
        assertEquals("create:true", reports.calls.last())
        assertEquals(ReportPhase.Summary, state.phase)
        assertFalse(state.contentEvaluated)
        assertNull(state.error)
    }

    @Test fun otherCreateErrorsDoNotOfferPartial() {
        val reports = FakeReports(Result.failure(AppError.fromCode("report_not_found")), Result.failure(AppError.fromCode("not_finished")))
        assertFalse(vm(reports).uiState.value.canSkipEvaluation)
    }

    @Test fun feedbackVisibleFollowsSettings() {
        val state = vm(FakeReports(Result.success(report())), feedback = false).uiState.value
        assertFalse(state.feedbackVisible)
    }
}
