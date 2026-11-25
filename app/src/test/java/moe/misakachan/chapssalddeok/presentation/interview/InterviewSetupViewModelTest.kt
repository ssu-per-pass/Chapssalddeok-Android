package moe.misakachan.chapssalddeok.presentation.interview

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import moe.misakachan.chapssalddeok.domain.error.AppError
import moe.misakachan.chapssalddeok.domain.interview.InterviewMode
import moe.misakachan.chapssalddeok.domain.interview.InterviewOptions
import moe.misakachan.chapssalddeok.presentation.resume.ResumeItem
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class InterviewSetupViewModelTest {
    private val repo = FakeInterviews()
    private val configs = InterviewLaunchConfigs()
    private val recorder = FakeRecorder()
    private var hasCamera = true

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After fun tearDown() = Dispatchers.resetMain()

    private fun vm(profileJob: String? = "프로필 직무") =
        InterviewSetupViewModel(InterviewStarter(repo, configs), FakeUsers(profileJob), recorder, { hasCamera })

    private val withRole = ResumeItem("r1", "a.pdf", "11.01 등록", "이력서 직무")
    private val noRole = ResumeItem("r2", "b.pdf", "11.02 등록")

    @Test fun startsWithTheProfileJobRole() {
        assertEquals("프로필 직무", vm().uiState.value.jobRole)
    }

    @Test fun firstResumeIsSelectedAndItsJobRoleWins() {
        val vm = vm()
        vm.onResumesLoaded(listOf(withRole, noRole))
        assertEquals("r1", vm.uiState.value.selectedResumeId)
        assertEquals("이력서 직무", vm.uiState.value.jobRole)
    }

    @Test fun resumeWithoutJobRoleFallsBackToTheProfile() {
        val vm = vm()
        vm.onResumesLoaded(listOf(withRole, noRole))
        vm.selectResume(noRole)
        assertEquals("프로필 직무", vm.uiState.value.jobRole)
        vm.setJobRole("직접 입력")
        vm.onResumesLoaded(listOf(withRole, noRole)) // 같은 선택이면 건드리지 않는다
        assertEquals("직접 입력", vm.uiState.value.jobRole)
    }

    @Test fun deletedSelectionMovesToTheNewestResume() {
        val vm = vm()
        vm.onResumesLoaded(listOf(withRole, noRole))
        vm.selectResume(noRole)
        vm.onResumesLoaded(listOf(withRole))
        assertEquals("r1", vm.uiState.value.selectedResumeId)
        vm.onResumesLoaded(emptyList())
        assertNull(vm.uiState.value.selectedResumeId)
    }

    @Test fun grantedPermissionsMakeTheEnvironmentReady() {
        val vm = vm()
        vm.onResumesLoaded(listOf(withRole))
        assertFalse(vm.uiState.value.canStart)
        vm.onPermissions(mic = true, camera = true)
        val env = vm.uiState.value.environment
        assertTrue(env.micDetected)
        assertTrue(env.cameraReady)
        assertNull(env.cameraError)
        assertEquals(0.4f, env.micLevel, 0.001f)
        assertTrue(vm.uiState.value.canStart)
    }

    @Test fun deniedPermissionsMapToErrorStates() {
        val vm = vm()
        vm.onResumesLoaded(listOf(withRole))
        vm.onPermissions(mic = false, camera = false)
        val env = vm.uiState.value.environment
        assertFalse(env.micDetected)
        assertEquals(InterviewSetupViewModel.CAMERA_DENIED, env.cameraError)
        assertEquals(InterviewSetupViewModel.MIC_DENIED, env.notice)
        assertFalse(vm.uiState.value.canStart)
        // 음성으로 바꾸고 마이크만 허용하면 시작할 수 있다.
        vm.setMedia(InterviewMedia.VOICE)
        vm.onPermissions(mic = true, camera = false)
        assertTrue(vm.uiState.value.canStart)
    }

    @Test fun missingCameraAndSilentMicAreReported() {
        hasCamera = false
        recorder.levelValues = listOf(0f, 0f)
        val vm = vm()
        vm.onPermissions(mic = true, camera = true)
        assertEquals(InterviewSetupViewModel.NO_CAMERA, vm.uiState.value.environment.cameraError)
        assertFalse(vm.uiState.value.environment.micDetected)
    }

    @Test fun micOpenFailureIsNotDetected() {
        recorder.levelsFailure = IllegalStateException("busy")
        val vm = vm()
        vm.onPermissions(mic = true, camera = true)
        assertFalse(vm.uiState.value.environment.micDetected)
        assertEquals(InterviewSetupViewModel.MIC_FAILED, vm.uiState.value.environment.notice)
    }

    @Test fun testRecordingReportsLevel() {
        val vm = vm()
        vm.onPermissions(mic = true, camera = true)
        recorder.levelValues = listOf(0.05f, 0.3f)
        vm.testRecording()
        assertEquals(0.3f, vm.uiState.value.environment.micLevel, 0.001f)
        assertEquals("녹음 테스트 완료 · 입력 정상", vm.uiState.value.environment.notice)
        recorder.levelValues = listOf(0.03f)
        vm.testRecording()
        assertTrue(vm.uiState.value.environment.notice!!.contains("소리가 작아요"))
    }

    @Test fun startCreatesAMockInterviewWithTheChosenOptions() {
        val vm = vm()
        vm.onResumesLoaded(listOf(withRole))
        vm.onPermissions(mic = true, camera = true)
        vm.setLength(InterviewLength.LONG)
        vm.setFollowUp(false)
        vm.setMode(InterviewModeOption.REAL)
        vm.setShowInterviewer(true)
        vm.setInterviewerFace("차분한 찹쌀떡")
        vm.start()
        assertEquals(
            InterviewOptions(resumeId = "r1", jobRole = "이력서 직무", mode = InterviewMode.MOCK, questionCount = 7, followUp = false),
            repo.lastOptions,
        )
        assertEquals("sess", vm.uiState.value.startedSessionId)
        assertFalse(vm.uiState.value.starting)
        assertEquals(RoomLaunchConfig(practice = false, video = true, immersive = true, face = "차분한 찹쌀떡", jobRole = "이력서 직무"), configs.get("sess"))
        vm.onStartedHandled()
        assertNull(vm.uiState.value.startedSessionId)
    }

    @Test fun lengthMapsToQuestionCount() {
        listOf(InterviewLength.SHORT to 3, InterviewLength.MEDIUM to 5, InterviewLength.LONG to 7).forEach { (length, count) ->
            val vm = vm()
            vm.onResumesLoaded(listOf(withRole))
            vm.onPermissions(mic = true, camera = true)
            vm.setLength(length)
            vm.start()
            assertEquals(count, repo.lastOptions?.questionCount)
            assertEquals(true, repo.lastOptions?.followUp)
        }
    }

    @Test fun createFailureIsShownAndCanBeRetried() {
        repo.created = Result.failure(AppError.fromCode("ai_unavailable"))
        val vm = vm()
        vm.onResumesLoaded(listOf(withRole))
        vm.onPermissions(mic = true, camera = true)
        vm.start()
        val state = vm.uiState.value
        assertEquals(AppError.fromCode("ai_unavailable").message, state.error)
        assertFalse(state.starting)
        assertNull(state.startedSessionId)
        assertTrue(state.canStart)
    }

    @Test fun cannotStartWithoutAnEnvironmentCheck() {
        val vm = vm()
        vm.onResumesLoaded(listOf(withRole))
        vm.start()
        assertNull(repo.lastOptions)
    }

    @Test fun retryQuestionNeedsNoResume() = runTest {
        val id = InterviewStarter(repo, configs).retryQuestion("구체적인 결정을 설명해주세요.")
        assertEquals("sess", id.getOrNull())
        assertEquals(listOf("구체적인 결정을 설명해주세요."), repo.lastOptions?.questions)
        assertNull(repo.lastOptions?.resumeId)
    }
}
