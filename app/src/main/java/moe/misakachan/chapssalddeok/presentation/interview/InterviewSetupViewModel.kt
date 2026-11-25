package moe.misakachan.chapssalddeok.presentation.interview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import moe.misakachan.chapssalddeok.domain.error.AppError
import moe.misakachan.chapssalddeok.domain.interview.InterviewOptions
import moe.misakachan.chapssalddeok.domain.user.UserRepository
import moe.misakachan.chapssalddeok.presentation.resume.ResumeItem

/**
 * 면접 설정 화면 상태. 이력서 목록은 이력서 ViewModel에서 [onResumesLoaded]로 받고,
 * 마이크·카메라 점검은 화면이 권한을 확인한 뒤 [onPermissions]로 알려 주면 여기서 실제 입력을 잰다.
 */
class InterviewSetupViewModel(
    private val starter: InterviewStarter,
    private val users: UserRepository,
    private val recorder: AudioRecorder,
    private val cameras: CameraAvailability,
) : ViewModel() {
    private val _uiState = MutableStateFlow(InterviewSetupUiState(jobRole = users.profile.value?.jobRole.orEmpty()))
    val uiState: StateFlow<InterviewSetupUiState> = _uiState.asStateFlow()

    private var micGranted = false
    private var probe: Job? = null

    init {
        // 프로필이 늦게 오면, 아직 직무가 비어 있을 때만 희망 직무로 채운다.
        viewModelScope.launch {
            users.profile.collect { profile ->
                _uiState.update { s -> if (s.jobRole.isBlank()) s.copy(jobRole = profile?.jobRole.orEmpty()) else s }
            }
        }
    }

    /** 이력서 목록이 바뀌었다. 고른 이력서가 없어졌거나 처음이면 가장 위(최신) 이력서를 고르고 직무를 채운다. */
    fun onResumesLoaded(list: List<ResumeItem>) {
        _uiState.update { s ->
            val kept = list.firstOrNull { it.id == s.selectedResumeId }
            val chosen = kept ?: list.firstOrNull()
            when {
                chosen == null -> s.copy(resumes = list, selectedResumeId = null)
                kept != null -> s.copy(resumes = list)
                else -> s.copy(resumes = list, selectedResumeId = chosen.id, jobRole = roleFor(chosen, s.jobRole))
            }
        }
    }

    fun selectResume(resume: ResumeItem) = _uiState.update { it.copy(selectedResumeId = resume.id, jobRole = roleFor(resume, it.jobRole)) }

    /** 이력서의 직무, 없으면 프로필의 희망 직무, 그것도 없으면 지금 값. */
    private fun roleFor(resume: ResumeItem, current: String) =
        resume.jobRole.ifBlank { users.profile.value?.jobRole.orEmpty() }.ifBlank { current }

    fun setJobRole(value: String) = _uiState.update { it.copy(jobRole = value) }
    fun setMode(value: InterviewModeOption) = _uiState.update { it.copy(mode = value) }
    fun setMedia(value: InterviewMedia) = _uiState.update { it.copy(media = value) }
    fun setLength(value: InterviewLength) = _uiState.update { it.copy(length = value) }
    fun setFollowUp(value: Boolean) = _uiState.update { it.copy(followUp = value) }
    fun setShowInterviewer(value: Boolean) = _uiState.update { it.copy(showInterviewer = value) }
    fun setInterviewerFace(value: String) = _uiState.update { it.copy(interviewerFace = value) }

    /**
     * 권한을 확인(요청)한 결과. 카메라는 권한과 기기 카메라가 있어야 준비 완료이고,
     * 마이크는 권한이 있을 때 잠깐 실제 입력을 재서 소리가 들어오는지 본다.
     */
    fun onPermissions(mic: Boolean, camera: Boolean) {
        micGranted = mic
        val hasCamera = cameras.hasCamera()
        _uiState.update { s ->
            s.copy(
                environment = s.environment.copy(
                    cameraReady = camera && hasCamera,
                    cameraError = when {
                        !hasCamera -> NO_CAMERA
                        !camera -> CAMERA_DENIED
                        else -> null
                    },
                ),
            )
        }
        if (mic) measureMic(MIC_CHECK_MS, test = false) else micUnavailable(MIC_DENIED)
    }

    /** "테스트 녹음": 몇 초 동안 입력 크기를 보여 주고, 말소리가 들어왔는지 안내한다. */
    fun testRecording() {
        if (!micGranted) micUnavailable(MIC_DENIED) else measureMic(MIC_TEST_MS, test = true)
    }

    private fun measureMic(durationMs: Long, test: Boolean) {
        probe?.cancel()
        _uiState.update { it.copy(environment = it.environment.copy(micLevel = 0f, notice = if (test) "마이크에 대고 말해 보세요." else null)) }
        probe = viewModelScope.launch {
            var peak = 0f
            val opened = try {
                withTimeoutOrNull(durationMs) {
                    recorder.levels().collect { level ->
                        peak = maxOf(peak, level)
                        _uiState.update { it.copy(environment = it.environment.copy(micLevel = level)) }
                    }
                }
                true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                false
            }
            if (!opened) {
                micUnavailable(MIC_FAILED)
                return@launch
            }
            _uiState.update {
                it.copy(
                    environment = it.environment.copy(
                        micLevel = peak,
                        micDetected = peak >= DETECT_LEVEL,
                        notice = when {
                            peak < DETECT_LEVEL -> "마이크 입력이 거의 없어요. 마이크가 가려지지 않았는지 확인해 주세요."
                            test && peak < SPEECH_LEVEL -> "소리가 작아요. 마이크에 조금 더 가까이 말해 보세요."
                            test -> "녹음 테스트 완료 · 입력 정상"
                            else -> null
                        },
                    ),
                )
            }
        }
    }

    private fun micUnavailable(message: String) {
        probe?.cancel()
        _uiState.update { it.copy(environment = it.environment.copy(micDetected = false, micLevel = 0f, notice = message)) }
    }

    /** 면접을 서버에 만든다. 성공하면 [InterviewSetupUiState.startedSessionId]에 세션 id가 들어간다. */
    fun start() {
        val s = _uiState.value
        val resumeId = s.selectedResumeId
        if (!s.canStart || resumeId == null) return
        val role = s.jobRole.trim().take(MAX_JOB_ROLE)
        _uiState.update { it.copy(starting = true, error = null) }
        viewModelScope.launch {
            val options = InterviewOptions(
                resumeId = resumeId,
                jobRole = role.ifBlank { null },
                questionCount = s.length.questions,
                followUp = s.followUp,
            )
            val config = RoomLaunchConfig(
                practice = s.mode == InterviewModeOption.PRACTICE,
                video = s.media == InterviewMedia.VIDEO,
                immersive = s.showInterviewer,
                face = s.interviewerFace,
                jobRole = role,
            )
            starter.start(options, config).fold(
                onSuccess = { id -> _uiState.update { it.copy(starting = false, startedSessionId = id) } },
                onFailure = { e -> _uiState.update { it.copy(starting = false, error = (e as? AppError)?.message ?: AppError.UNKNOWN_MESSAGE) } },
            )
        }
    }

    /** 화면이 면접방으로 이동했다. */
    fun onStartedHandled() = _uiState.update { it.copy(startedSessionId = null) }

    companion object {
        const val MIC_CHECK_MS = 1_500L
        const val MIC_TEST_MS = 3_000L

        /** 이보다 작으면 마이크가 막혔거나 꺼진 것으로 본다(완전 무음). */
        const val DETECT_LEVEL = 0.015f

        /** 테스트 녹음에서 말소리로 인정하는 크기. */
        const val SPEECH_LEVEL = 0.1f
        const val MAX_JOB_ROLE = 100
        const val CAMERA_DENIED = "카메라 권한이 필요해요. 설정에서 허용하거나 음성 면접으로 진행해 주세요."
        const val NO_CAMERA = "이 기기에서 카메라를 찾을 수 없어요. 음성 면접으로 진행해 주세요."
        const val MIC_DENIED = "마이크 권한이 필요해요. 권한을 허용한 뒤 다시 확인해 주세요."
        const val MIC_FAILED = "마이크를 열 수 없어요. 다른 앱이 쓰고 있지 않은지 확인해 주세요."
    }
}
