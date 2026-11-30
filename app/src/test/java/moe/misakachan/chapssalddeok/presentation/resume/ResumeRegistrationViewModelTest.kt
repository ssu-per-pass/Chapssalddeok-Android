package moe.misakachan.chapssalddeok.presentation.resume

import java.io.IOException
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import moe.misakachan.chapssalddeok.domain.error.AppError
import moe.misakachan.chapssalddeok.domain.resume.ResumeDetail
import moe.misakachan.chapssalddeok.domain.resume.ResumeSummary
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class ResumeRegistrationViewModelTest {
    private class FakeFiles : PdfFileReader {
        var info = PdfFileInfo("cv.pdf", 1000L)
        var bytes = ByteArray(10)
        var infoError: Exception? = null
        var readError: Exception? = null
        var reads = 0
        override suspend fun info(uri: String): PdfFileInfo = infoError?.let { throw it } ?: info
        override suspend fun readBytes(uri: String, maxBytes: Long): ByteArray {
            reads++
            readError?.let { throw it }
            return bytes
        }
    }

    private val files = FakeFiles()
    private val repo = FakeResumes()

    private fun summary(role: String? = null) = ResumeSummary("r1", "cv.pdf", 5, Instant.parse("2026-11-17T01:00:00Z"), role)

    private fun vm(profileRole: String? = "프로필직무"): ResumeRegistrationViewModel {
        repo.uploadResult = Result.success(summary("프로필직무"))
        repo.detailResult = Result.success(ResumeDetail(summary("프로필직무"), "추출된 글"))
        repo.updateResult = Result.success(summary("새 직무"))
        return ResumeRegistrationViewModel(repo, FakeUsers(profileRole), files, kotlinx.coroutines.CoroutineScope(UnconfinedTestDispatcher()))
    }

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun jobRoleDefaultsToProfile() {
        assertEquals("프로필직무", vm().uiState.value.jobRole)
    }

    @Test fun pickingSmallFileMovesToFileStep() {
        val vm = vm()
        vm.onFilePicked("content://a")
        val s = vm.uiState.value
        assertEquals(RegistrationStep.FILE, s.step)
        assertEquals("cv.pdf", s.fileName)
        assertEquals(1000L, s.fileSize)
        assertNull(s.error)
    }

    @Test fun oversizedFileRejectedBeforeReading() {
        val vm = vm()
        files.info = PdfFileInfo("big.pdf", MAX_PDF_BYTES + 1)
        vm.onFilePicked("content://a")
        assertEquals(RegistrationStep.PICK, vm.uiState.value.step)
        assertEquals(ResumeRegistrationViewModel.TOO_LARGE, vm.uiState.value.error)
        assertEquals(0, files.reads)
    }

    @Test fun unreadableFileShowsError() {
        val vm = vm()
        files.infoError = IOException("x")
        vm.onFilePicked("content://a")
        assertEquals(RegistrationStep.PICK, vm.uiState.value.step)
        assertEquals(ResumeRegistrationViewModel.READ_FAILED, vm.uiState.value.error)
    }

    @Test fun uploadThenDetailShowsServerText() {
        val vm = vm()
        vm.onFilePicked("content://a")
        vm.onJobRoleChange("  백엔드 ")
        vm.upload()
        val s = vm.uiState.value
        assertEquals(listOf(Triple("cv.pdf", 10, "백엔드")), repo.uploads)
        assertEquals(RegistrationStep.REVIEW, s.step)
        assertEquals("추출된 글", s.extractedText)
        assertEquals("r1", s.resumeId)
        assertNull(s.busy)
    }

    @Test fun uploadErrorIsSurfacedAndStaysOnFileStep() {
        val vm = vm()
        repo.uploadResult = Result.failure(AppError.fromCode("no_text"))
        vm.onFilePicked("content://a")
        vm.upload()
        val s = vm.uiState.value
        assertEquals(RegistrationStep.FILE, s.step)
        assertNotNull(s.error)
        assertEquals(AppError.fromCode("no_text").message, s.error)
        assertNull(s.busy)
        assertEquals(0, repo.getCalls)
    }

    @Test fun detailFailureRetryDoesNotUploadAgain() {
        val vm = vm()
        repo.detailResult = Result.failure(AppError.network())
        vm.onFilePicked("content://a")
        vm.upload()
        assertEquals(RegistrationStep.FILE, vm.uiState.value.step)
        assertEquals("r1", vm.uiState.value.resumeId)
        repo.detailResult = Result.success(ResumeDetail(summary("프로필직무"), "글"))
        vm.upload()
        assertEquals(1, repo.uploads.size)
        assertEquals(RegistrationStep.REVIEW, vm.uiState.value.step)
    }

    @Test fun tooLargeWhileReadingShowsLimitMessage() {
        val vm = vm()
        files.readError = PdfTooLargeException()
        vm.onFilePicked("content://a")
        vm.upload()
        assertEquals(ResumeRegistrationViewModel.TOO_LARGE, vm.uiState.value.error)
        assertTrue(repo.uploads.isEmpty())
    }

    @Test fun confirmWithoutRoleChangeSkipsUpdate() {
        val vm = vm()
        vm.onFilePicked("content://a")
        vm.upload()
        vm.confirm()
        assertTrue(repo.roleUpdates.isEmpty())
        assertEquals(RegistrationStep.DONE, vm.uiState.value.step)
    }

    @Test fun confirmWithChangedRoleUpdatesOnce() {
        val vm = vm()
        vm.onFilePicked("content://a")
        vm.upload()
        vm.onJobRoleChange(" 새 직무 ")
        vm.confirm()
        assertEquals(listOf("r1" to "새 직무"), repo.roleUpdates)
        assertEquals(RegistrationStep.DONE, vm.uiState.value.step)
    }

    @Test fun updateFailureStaysOnReview() {
        val vm = vm()
        repo.updateResult = Result.failure(AppError.network())
        vm.onFilePicked("content://a")
        vm.upload()
        vm.onJobRoleChange("다른")
        vm.confirm()
        assertEquals(RegistrationStep.REVIEW, vm.uiState.value.step)
        assertEquals("인터넷 연결을 확인해 주세요.", vm.uiState.value.error)
    }

    @Test fun changeFileDiscardsUploadedResume() {
        val vm = vm()
        vm.onFilePicked("content://a")
        vm.upload()
        vm.changeFile()
        assertEquals(listOf("r1"), repo.deleted)
        assertEquals(RegistrationStep.PICK, vm.uiState.value.step)
        assertNull(vm.uiState.value.resumeId)
    }

    private fun ResumeRegistrationViewModel.clear() {
        ViewModel::class.java.getDeclaredMethod("onCleared").apply { isAccessible = true }.invoke(this)
    }

    @Test fun uploadNeedsAJobRole() {
        val vm = vm(profileRole = null)
        vm.onFilePicked("content://a")
        vm.upload()
        assertEquals(ResumeRegistrationViewModel.JOB_ROLE_REQUIRED, vm.uiState.value.error)
        assertEquals(RegistrationStep.FILE, vm.uiState.value.step)
        assertTrue(repo.uploads.isEmpty())
    }

    @Test fun leavingBeforeFinishingDeletesTheUploadedResume() {
        val vm = vm()
        vm.onFilePicked("content://a")
        vm.upload()
        vm.clear()
        assertEquals(listOf("r1"), repo.deleted)
    }

    @Test fun leavingAfterFinishingKeepsTheResume() {
        val vm = vm()
        vm.onFilePicked("content://a")
        vm.upload()
        vm.confirm()
        vm.clear()
        assertTrue(repo.deleted.isEmpty())
    }
}
