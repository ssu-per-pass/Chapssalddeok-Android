package moe.misakachan.chapssalddeok.presentation.resume

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import moe.misakachan.chapssalddeok.domain.error.AppError
import moe.misakachan.chapssalddeok.domain.resume.ResumeDetail
import moe.misakachan.chapssalddeok.domain.resume.ResumeRepository
import moe.misakachan.chapssalddeok.domain.resume.ResumeSummary
import moe.misakachan.chapssalddeok.domain.user.ProfileUpdate
import moe.misakachan.chapssalddeok.domain.user.UserProfile
import moe.misakachan.chapssalddeok.domain.user.UserRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

/** 테스트용 가짜 저장소들(등록 ViewModel 테스트도 함께 쓴다). */
internal class FakeUsers(role: String? = null) : UserRepository {
    override val profile = MutableStateFlow<UserProfile?>(UserProfile("u1", "a@b.com", "민지", role, null, null))
    override suspend fun me() = Result.success(profile.value!!)
    override suspend fun updateProfile(update: ProfileUpdate) = Result.success(profile.value!!)
}

internal class FakeResumes(var list: Result<List<ResumeSummary>> = Result.success(emptyList())) : ResumeRepository {
    var deleteResult: Result<Unit> = Result.success(Unit)
    var uploadResult: Result<ResumeSummary>? = null
    var detailResult: Result<ResumeDetail>? = null
    var updateResult: Result<ResumeSummary>? = null
    val deleted = mutableListOf<String>()
    val uploads = mutableListOf<Triple<String, Int, String?>>()
    val roleUpdates = mutableListOf<Pair<String, String?>>()
    var getCalls = 0

    override suspend fun list() = list
    override suspend fun get(id: String): Result<ResumeDetail> { getCalls++; return detailResult!! }
    override suspend fun upload(fileName: String, pdf: ByteArray, jobRole: String?): Result<ResumeSummary> {
        uploads += Triple(fileName, pdf.size, jobRole)
        return uploadResult!!
    }
    override suspend fun delete(id: String): Result<Unit> { deleted += id; return deleteResult }
    override suspend fun updateJobRole(id: String, jobRole: String?): Result<ResumeSummary> {
        roleUpdates += id to jobRole
        return updateResult!!
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ResumeViewModelTest {
    private val zone = ZoneId.of("Asia/Seoul")
    private fun summary(id: String, at: String, role: String? = null) = ResumeSummary(id, "$id.pdf", 100, Instant.parse(at), role)

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun startsLoading() {
        assertTrue(ResumeViewModel(FakeResumes(), FakeUsers(), zone).uiState.value.loading)
    }

    @Test fun refreshMapsNewestFirstInLocalTime() {
        val repo = FakeResumes(Result.success(listOf(
            summary("old", "2026-11-02T01:00:00Z"),
            summary("new", "2026-11-17T16:00:00Z", "백엔드"), // 서울은 11-18 01:00
        )))
        val vm = ResumeViewModel(repo, FakeUsers(), zone)
        vm.refresh()
        val state = vm.uiState.value
        assertFalse(state.loading)
        assertNull(state.error)
        assertEquals("민지", state.userName)
        assertEquals(listOf(ResumeItem("new", "new.pdf", "11.18 등록", "백엔드"), ResumeItem("old", "old.pdf", "11.02 등록")), state.resumes)
        assertEquals("11.18 등록 · 백엔드", state.resumes.first().subtitle)
    }

    @Test fun emptyListIsNotAnError() {
        val vm = ResumeViewModel(FakeResumes(), FakeUsers(), zone)
        vm.refresh()
        assertTrue(vm.uiState.value.resumes.isEmpty())
        assertNull(vm.uiState.value.error)
    }

    @Test fun refreshFailureKeepsListAndShowsMessage() {
        val repo = FakeResumes(Result.success(listOf(summary("a", "2026-11-02T01:00:00Z"))))
        val vm = ResumeViewModel(repo, FakeUsers(), zone)
        vm.refresh()
        repo.list = Result.failure(AppError.network())
        vm.refresh()
        assertEquals(1, vm.uiState.value.resumes.size)
        assertEquals("인터넷 연결을 확인해 주세요.", vm.uiState.value.error)
        assertFalse(vm.uiState.value.loading)
    }

    @Test fun uploadBlockedAtLimit() {
        val repo = FakeResumes(Result.success((1..5).map { summary("r$it", "2026-11-0${it}T01:00:00Z") }))
        val vm = ResumeViewModel(repo, FakeUsers(), zone)
        vm.refresh()
        assertFalse(vm.requestUpload())
        assertEquals(ResumeViewModel.LIMIT_MESSAGE, vm.uiState.value.error)
    }

    @Test fun uploadAllowedBelowLimit() {
        val repo = FakeResumes(Result.success((1..4).map { summary("r$it", "2026-11-0${it}T01:00:00Z") }))
        val vm = ResumeViewModel(repo, FakeUsers(), zone)
        vm.refresh()
        assertTrue(vm.requestUpload())
        assertNull(vm.uiState.value.error)
    }

    @Test fun deleteSuccessRemovesItem() {
        val repo = FakeResumes(Result.success(listOf(summary("a", "2026-11-02T01:00:00Z"), summary("b", "2026-11-03T01:00:00Z"))))
        val vm = ResumeViewModel(repo, FakeUsers(), zone)
        vm.refresh()
        vm.delete(vm.uiState.value.resumes.first { it.id == "a" })
        assertEquals(listOf("a"), repo.deleted)
        assertEquals(listOf("b"), vm.uiState.value.resumes.map { it.id })
        assertNull(vm.uiState.value.deletingId)
    }

    @Test fun deleteFailureKeepsItemAndShowsMessage() {
        val repo = FakeResumes(Result.success(listOf(summary("a", "2026-11-02T01:00:00Z"))))
        repo.deleteResult = Result.failure(AppError.network())
        val vm = ResumeViewModel(repo, FakeUsers(), zone)
        vm.refresh()
        vm.delete(vm.uiState.value.resumes.first())
        assertEquals(1, vm.uiState.value.resumes.size)
        assertEquals("인터넷 연결을 확인해 주세요.", vm.uiState.value.error)
        assertNull(vm.uiState.value.deletingId)
    }
}
