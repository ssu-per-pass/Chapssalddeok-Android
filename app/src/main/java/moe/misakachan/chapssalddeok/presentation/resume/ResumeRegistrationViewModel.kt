package moe.misakachan.chapssalddeok.presentation.resume

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import moe.misakachan.chapssalddeok.domain.error.AppError
import moe.misakachan.chapssalddeok.domain.resume.ResumeRepository
import moe.misakachan.chapssalddeok.domain.user.UserRepository
import moe.misakachan.chapssalddeok.domain.user.shownName

/** 등록 단계. 화면의 진행 표시와 같은 번호다. */
object RegistrationStep {
    const val PICK = 0
    /** 파일을 골랐고 직무를 적는 중. */
    const val FILE = 1
    /** 서버가 읽은 내용을 확인하는 중. */
    const val REVIEW = 2
    const val DONE = 3
}

/** 서버와 통신 중인 일. 올리고 읽는 데는 시간이 걸려 따로 안내한다. */
enum class RegistrationBusy { UPLOADING, SAVING }

/**
 * 이력서 등록 화면 상태. [fileSize]를 모르면 null, [resumeId]는 서버에 올라간 뒤에만 채워진다.
 * [extractedText]는 서버가 PDF에서 읽은 글이다.
 */
data class ResumeRegistrationUiState(
    val step: Int = RegistrationStep.PICK,
    val fileName: String = "",
    val fileSize: Long? = null,
    val jobRole: String = "",
    val extractedText: String = "",
    val resumeId: String? = null,
    val busy: RegistrationBusy? = null,
    val error: String? = null,
    val userName: String = "",
) {
    val uploading: Boolean get() = busy == RegistrationBusy.UPLOADING
    val saving: Boolean get() = busy == RegistrationBusy.SAVING
}

/**
 * 이력서 등록: PDF 고르기 → 올리고 추출 내용 확인 → 직무 확정 → 완료.
 * 크기 제한은 내용을 읽기 전에 [PdfFileReader.info]로 먼저 거른다.
 */
class ResumeRegistrationViewModel(
    private val resumes: ResumeRepository,
    users: UserRepository,
    private val files: PdfFileReader,
    /** 화면을 떠난 뒤에도 끝나야 하는 정리 작업용. */
    private val appScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        ResumeRegistrationUiState(
            jobRole = users.profile.value?.jobRole.orEmpty(),
            userName = users.profile.value?.shownName().orEmpty(),
        ),
    )
    val uiState: StateFlow<ResumeRegistrationUiState> = _uiState.asStateFlow()

    private var pickedUri: String? = null

    /** 서버에 저장된 지원 직무. 확인 단계에서 바뀐 게 있을 때만 수정 요청을 보내려고 기억한다. */
    private var savedJobRole: String? = null

    /** 문서 선택기에서 파일을 골랐을 때. 너무 크면 읽지 않고 거절한다. */
    fun onFilePicked(uri: String) {
        if (_uiState.value.busy != null) return
        viewModelScope.launch {
            val info = try {
                files.info(uri)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(error = READ_FAILED) }
                return@launch
            }
            if (info.size != null && info.size > MAX_PDF_BYTES) {
                _uiState.update { it.copy(error = TOO_LARGE) }
                return@launch
            }
            discardUploaded()
            pickedUri = uri
            _uiState.update {
                it.copy(step = RegistrationStep.FILE, fileName = info.name, fileSize = info.size, resumeId = null, extractedText = "", error = null)
            }
        }
    }

    fun onJobRoleChange(value: String) = _uiState.update { it.copy(jobRole = value) }

    /** 파일을 올리고 추출된 내용을 가져온다. 올리기는 끝났는데 내용만 못 가져왔다면 다시 올리지 않고 내용만 다시 받는다. */
    fun upload() {
        val state = _uiState.value
        val uri = pickedUri
        if (state.busy != null || state.step != RegistrationStep.FILE || uri == null) return
        if (state.jobRole.isBlank()) {
            _uiState.update { it.copy(error = JOB_ROLE_REQUIRED) }
            return
        }
        _uiState.update { it.copy(busy = RegistrationBusy.UPLOADING, error = null) }
        viewModelScope.launch {
            var id = state.resumeId
            if (id == null) {
                val bytes = try {
                    files.readBytes(uri, MAX_PDF_BYTES)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: PdfTooLargeException) {
                    return@launch fail(TOO_LARGE)
                } catch (e: Exception) {
                    return@launch fail(READ_FAILED)
                }
                val summary = resumes.upload(state.fileName, bytes, state.jobRole.trim().ifBlank { null })
                    .getOrElse { return@launch fail(messageOf(it)) }
                id = summary.id
                savedJobRole = summary.jobRole
                _uiState.update { it.copy(resumeId = id) }
            }
            resumes.get(id).fold(
                onSuccess = { detail ->
                    savedJobRole = detail.summary.jobRole
                    _uiState.update { it.copy(step = RegistrationStep.REVIEW, extractedText = detail.text, busy = null) }
                },
                onFailure = { fail(messageOf(it)) },
            )
        }
    }

    /** 확인을 마친다. 직무를 고쳤을 때만 서버에 수정 요청을 보낸다. */
    fun confirm() {
        val state = _uiState.value
        val id = state.resumeId
        if (state.busy != null || state.step != RegistrationStep.REVIEW || id == null) return
        val role = state.jobRole.trim()
        if (role == savedJobRole.orEmpty().trim()) {
            _uiState.update { it.copy(step = RegistrationStep.DONE, error = null) }
            return
        }
        _uiState.update { it.copy(busy = RegistrationBusy.SAVING, error = null) }
        viewModelScope.launch {
            resumes.updateJobRole(id, role.ifBlank { null }).fold(
                onSuccess = { summary ->
                    savedJobRole = summary.jobRole
                    _uiState.update { it.copy(step = RegistrationStep.DONE, busy = null) }
                },
                onFailure = { fail(messageOf(it)) },
            )
        }
    }

    /** 확인 단계에서 파일·직무 입력으로 돌아간다. 이미 올라간 이력서는 그대로 둔다. */
    fun back() {
        if (_uiState.value.busy == null && _uiState.value.step == RegistrationStep.REVIEW) {
            _uiState.update { it.copy(step = RegistrationStep.FILE, error = null) }
        }
    }

    /** 다른 파일로 처음부터 다시 한다. 이미 올라간 이력서는 지운다(실패해도 무시). */
    fun changeFile() {
        if (_uiState.value.busy != null) return
        discardUploaded()
        pickedUri = null
        _uiState.update { it.copy(step = RegistrationStep.PICK, fileName = "", fileSize = null, resumeId = null, extractedText = "", error = null) }
    }

    fun dismissError() = _uiState.update { it.copy(error = null) }

    /** 등록을 끝내지 않고 나가면(뒤로 가기 등) 올라간 이력서를 지운다. 끝낸 뒤에는 그대로 둔다. */
    override fun onCleared() {
        val state = _uiState.value
        val id = state.resumeId
        if (id != null && state.step != RegistrationStep.DONE) appScope.launch { runCatching { resumes.delete(id) } }
    }

    private fun discardUploaded() {
        val id = _uiState.value.resumeId ?: return
        viewModelScope.launch { resumes.delete(id) }
    }

    private fun fail(message: String) = _uiState.update { it.copy(busy = null, error = message) }

    private fun messageOf(e: Throwable) = (e as? AppError)?.message ?: AppError.UNKNOWN_MESSAGE

    companion object {
        const val TOO_LARGE = "PDF는 5MB까지 올릴 수 있어요. 더 작은 파일을 골라 주세요."
        const val JOB_ROLE_REQUIRED = "지원 직무를 입력해 주세요."
        const val READ_FAILED = "파일을 읽을 수 없어요. 다른 PDF를 골라 주세요."
    }
}
