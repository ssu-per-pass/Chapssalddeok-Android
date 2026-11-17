package moe.misakachan.chapssalddeok.presentation.debug

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.takeWhile
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import moe.misakachan.chapssalddeok.data.auth.GoogleSignIn
import moe.misakachan.chapssalddeok.data.remote.ApiException
import moe.misakachan.chapssalddeok.data.remote.ClientEvent
import moe.misakachan.chapssalddeok.data.remote.CreateInterviewRequest
import moe.misakachan.chapssalddeok.data.remote.InterviewSocketClient
import moe.misakachan.chapssalddeok.data.remote.ServerEvent
import moe.misakachan.chapssalddeok.data.remote.ServerApi
import moe.misakachan.chapssalddeok.ui.component.AppButton
import moe.misakachan.chapssalddeok.ui.component.AppScaffold
import moe.misakachan.chapssalddeok.ui.component.AppSecondaryButton
import moe.misakachan.chapssalddeok.ui.component.BodyText
import moe.misakachan.chapssalddeok.ui.component.SectionTitle
import moe.misakachan.chapssalddeok.ui.preview.TabletPhonePreview
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme
import org.koin.androidx.compose.koinViewModel

data class ConnectionCheckUiState(val signedInAs: String? = null, val log: List<String> = emptyList())

/** 서버 연동이 되는지 단계별로 눈으로 확인하는 개발용 화면. UI 작업이 끝나면 지워도 된다. */
class ConnectionCheckViewModel(
    private val api: ServerApi,
    private val google: GoogleSignIn,
    private val socket: InterviewSocketClient,
) : ViewModel() {
    private val _state = MutableStateFlow(ConnectionCheckUiState(signedInAs = google.currentEmail))
    val state: StateFlow<ConnectionCheckUiState> = _state.asStateFlow()

    private fun log(line: String) = _state.update { it.copy(log = (listOf(line) + it.log).take(30)) }

    private fun run(label: String, block: suspend () -> String) {
        viewModelScope.launch {
            log("… $label")
            val result = try {
                block()
            } catch (e: ApiException) {
                "실패 ${e.status} ${e.code}: ${e.message}"
            } catch (e: Exception) {
                "실패 ${e::class.simpleName}: ${e.message}"
            }
            log("$label → $result")
        }
    }

    fun health() = run("GET /health") { if (api.health()) "정상" else "비정상" }

    fun signIn(context: Context) = run("Google 로그인") {
        val email = google.signIn(context)
        _state.update { it.copy(signedInAs = email) }
        "로그인 $email"
    }

    fun signOut() {
        google.signOut()
        _state.update { it.copy(signedInAs = null) }
        log("로그아웃")
    }

    fun me() = run("GET /api/v1/me") { api.me().let { "id=${it.id} email=${it.email}" } }

    fun resumes() = run("GET /api/v1/resumes") { "${api.listResumes().size}개" }

    /** 선택한 PDF를 읽어 올린다. 서버는 5MB, 20쪽, 사용자당 5개까지 받는다. */
    fun uploadResume(context: Context, uri: Uri) = run("POST /api/v1/resumes") {
        val resolver = context.contentResolver
        val name = resolver.query(uri, null, null, null, null)?.use { c ->
            val i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (c.moveToFirst() && i >= 0) c.getString(i) else null
        } ?: "resume.pdf"
        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: error("파일을 읽을 수 없습니다")
        val r = api.uploadResume(name, bytes)
        "${r.fileName} ${bytes.size}바이트 → 텍스트 ${r.textLength}자 (id=${r.id.take(8)})"
    }

    /** 가장 최근 이력서로 면접을 만든다. 서버가 질문 5개를 AI로 만들기 때문에 몇 초 걸린다. */
    fun createInterview() = run("POST /api/v1/interviews") {
        val resume = api.listResumes().firstOrNull() ?: error("이력서가 없습니다. 먼저 올려 주세요.")
        val started = System.currentTimeMillis()
        val s = api.createInterview(CreateInterviewRequest(resumeId = resume.id, jobRole = "백엔드 개발자"))
        "세션 ${s.id.take(8)} ${s.status} (${System.currentTimeMillis() - started}ms)"
    }

    /**
     * 고른 WAV(16kHz·모노·16bit)로 면접 WebSocket을 끝까지 돌린다. 기본 질문 [ANSWERS]개에 같은 음성으로 답한 뒤 종료하고 리포트를 만든다.
     * 아직 시작 안 한(created) 면접이 있으면 그걸 쓰고, 없으면 새로 만든다.
     */
    fun runInterview(context: Context, uri: Uri) = run("WebSocket 면접") {
        val wav = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: error("파일을 읽을 수 없습니다")
        val pcm = wavToPcm(wav)
        val sessionId = api.history().firstOrNull { it.status == "created" }?.sessionId
            ?: api.createInterview(CreateInterviewRequest(resumeId = api.listResumes().first().id, jobRole = "백엔드 개발자")).id
        log("세션 ${sessionId.take(8)}, 음성 ${pcm.size}바이트(${pcm.size / 32000}초)")
        val conn = socket.connect(sessionId)
        var answered = 0
        var finished = false
        try {
            withTimeout(300_000) {
                conn.events.takeWhile { it !is ServerEvent.Finished }.collect { event ->
                    when (event) {
                        is ServerEvent.Question -> {
                            log("질문 ${event.number}/${event.total} 깊이${event.depth}: ${event.text.take(40)}")
                            if (answered >= ANSWERS) {
                                conn.send(ClientEvent.Finish)
                            } else {
                                answered++
                                conn.send(ClientEvent.AnswerStart(event.questionId))
                                for (from in pcm.indices step CHUNK) conn.sendAudio(pcm.copyOfRange(from, minOf(pcm.size, from + CHUNK)))
                                conn.send(ClientEvent.AnswerEnd(event.questionId, pcm.size / 32))
                                log("답변 전송 ($answered)")
                            }
                        }
                        is ServerEvent.Transcript -> log("전사: ${event.text}")
                        is ServerEvent.Filler -> log("멘트: ${event.text}")
                        is ServerEvent.Degraded -> log("꼬리질문 생략: ${event.reason}")
                        is ServerEvent.Error -> log("서버 오류 ${event.code}: ${event.message}")
                        ServerEvent.Finished -> Unit
                    }
                }
                finished = true
            }
        } finally {
            conn.close()
        }
        if (!finished) return@run "끝나지 않음"
        val started = System.currentTimeMillis()
        val report = api.createReport(sessionId)
        "종료. 리포트 ${report.verdictLabel} ${report.overallScore}점 (${System.currentTimeMillis() - started}ms)"
    }

    /** 가장 최근 면접의 리포트를 만든다(이미 있으면 그대로 돌려받는다). */
    fun report() = run("POST /api/v1/interviews/{id}/report") {
        val id = api.history().firstOrNull()?.sessionId ?: error("면접이 없습니다")
        val started = System.currentTimeMillis()
        val r = api.createReport(id)
        "${r.verdictLabel} ${r.overallScore}점 (${System.currentTimeMillis() - started}ms)"
    }

    fun history() = run("GET /api/v1/interviews") { "${api.history().size}건" }

    fun schedules() = run("GET /api/v1/phone-schedules") { "${api.listSchedules().size}건" }

    private companion object {
        const val ANSWERS = 2
        const val CHUNK = 32_000
    }
}

/** WAV에서 PCM만 꺼낸다. `data` 청크를 찾아서 헤더 길이가 달라도 된다. */
internal fun wavToPcm(wav: ByteArray): ByteArray {
    var i = 12
    while (i + 8 <= wav.size) {
        val id = String(wav, i, 4, Charsets.US_ASCII)
        val size = (wav[i + 4].toInt() and 0xff) or ((wav[i + 5].toInt() and 0xff) shl 8) or
            ((wav[i + 6].toInt() and 0xff) shl 16) or ((wav[i + 7].toInt() and 0xff) shl 24)
        if (id == "data") return wav.copyOfRange(i + 8, minOf(wav.size, i + 8 + size))
        i += 8 + size
    }
    error("WAV 형식이 아닙니다")
}

@Composable
fun ConnectionCheckRoute(onBack: () -> Unit, viewModel: ConnectionCheckViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    ConnectionCheckScreen(
        state, onBack,
        onHealth = viewModel::health,
        onSignIn = { viewModel.signIn(context) },
        onSignOut = viewModel::signOut,
        onMe = viewModel::me,
        onResumes = viewModel::resumes,
        onUploadResume = { viewModel.uploadResume(context, it) },
        onCreateInterview = viewModel::createInterview,
        onRunInterview = { viewModel.runInterview(context, it) },
        onReport = viewModel::report,
        onHistory = viewModel::history,
        onSchedules = viewModel::schedules,
    )
}

@Composable
fun ConnectionCheckScreen(
    state: ConnectionCheckUiState,
    onBack: () -> Unit,
    onHealth: () -> Unit,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onMe: () -> Unit,
    onResumes: () -> Unit,
    onUploadResume: (Uri) -> Unit,
    onCreateInterview: () -> Unit,
    onRunInterview: (Uri) -> Unit,
    onReport: () -> Unit,
    onHistory: () -> Unit,
    onSchedules: () -> Unit,
) {
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> if (uri != null) onUploadResume(uri) }
    val wavPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> if (uri != null) onRunInterview(uri) }
    AppScaffold(title = "서버 연결 확인", onBack = onBack) {
        BodyText("로그인: ${state.signedInAs ?: "안 됨"}")
        AppButton("1. 서버 상태(/health)", onHealth)
        if (state.signedInAs == null) AppButton("2. Google 로그인", onSignIn) else AppSecondaryButton("로그아웃", onSignOut)
        AppButton("3. 내 정보(/me)", onMe)
        AppSecondaryButton("이력서 목록", onResumes)
        AppButton("4. 이력서 PDF 올리기", { picker.launch("application/pdf") })
        AppButton("5. 면접 만들기(AI 질문 생성)", onCreateInterview)
        AppButton("6. 면접 진행(WAV 음성으로 답변)", { wavPicker.launch("audio/*") })
        AppSecondaryButton("최근 면접 리포트 만들기", onReport)
        AppSecondaryButton("면접 기록", onHistory)
        AppSecondaryButton("전화 면접 예약 목록", onSchedules)
        SectionTitle("결과")
        state.log.forEach { BodyText(it) }
    }
}

@TabletPhonePreview
@Composable
private fun ConnectionCheckPreview() {
    ChapssalddeokTheme {
        ConnectionCheckScreen(
            ConnectionCheckUiState("a@b.c", listOf("GET /health → 정상")),
            {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {},
        )
    }
}
