package moe.misakachan.chapssalddeok.presentation.debug

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import moe.misakachan.chapssalddeok.data.auth.GoogleSignIn
import moe.misakachan.chapssalddeok.data.remote.ApiException
import moe.misakachan.chapssalddeok.data.remote.CreateInterviewRequest
import moe.misakachan.chapssalddeok.data.remote.ServerApi
import moe.misakachan.chapssalddeok.ui.component.AppButton
import moe.misakachan.chapssalddeok.ui.component.AppScaffold
import moe.misakachan.chapssalddeok.ui.component.AppSecondaryButton
import moe.misakachan.chapssalddeok.ui.component.BodyText
import moe.misakachan.chapssalddeok.ui.component.SectionTitle
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme
import org.koin.androidx.compose.koinViewModel

data class ConnectionCheckUiState(val signedInAs: String? = null, val log: List<String> = emptyList())

/** 서버 연동이 되는지 단계별로 눈으로 확인하는 개발용 화면. UI 작업이 끝나면 지워도 된다. */
class ConnectionCheckViewModel(private val api: ServerApi, private val google: GoogleSignIn) : ViewModel() {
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

    fun history() = run("GET /api/v1/interviews") { "${api.history().size}건" }

    fun schedules() = run("GET /api/v1/phone-schedules") { "${api.listSchedules().size}건" }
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
    onHistory: () -> Unit,
    onSchedules: () -> Unit,
) {
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> if (uri != null) onUploadResume(uri) }
    AppScaffold(title = "서버 연결 확인", onBack = onBack) {
        BodyText("로그인: ${state.signedInAs ?: "안 됨"}")
        AppButton("1. 서버 상태(/health)", onHealth)
        if (state.signedInAs == null) AppButton("2. Google 로그인", onSignIn) else AppSecondaryButton("로그아웃", onSignOut)
        AppButton("3. 내 정보(/me)", onMe)
        AppSecondaryButton("이력서 목록", onResumes)
        AppButton("4. 이력서 PDF 올리기", { picker.launch("application/pdf") })
        AppButton("5. 면접 만들기(AI 질문 생성)", onCreateInterview)
        AppSecondaryButton("면접 기록", onHistory)
        AppSecondaryButton("전화 면접 예약 목록", onSchedules)
        SectionTitle("결과")
        state.log.forEach { BodyText(it) }
    }
}

@Preview(showBackground = true)
@Composable
private fun ConnectionCheckPreview() {
    ChapssalddeokTheme {
        ConnectionCheckScreen(
            ConnectionCheckUiState("a@b.c", listOf("GET /health → 정상")),
            {}, {}, {}, {}, {}, {}, {}, {}, {}, {},
        )
    }
}
