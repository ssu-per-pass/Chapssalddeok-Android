package moe.misakachan.chapssalddeok.presentation.resume

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import moe.misakachan.chapssalddeok.ui.component.AppButton
import moe.misakachan.chapssalddeok.ui.component.AppButtonVariant
import moe.misakachan.chapssalddeok.ui.component.layout.AppNavDestination
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme
import org.koin.androidx.compose.koinViewModel

/** 목록 한 줄. [createdAt]은 "11.17 등록"처럼 이미 보여줄 모양으로 만든 글이다. */
data class ResumeItem(val id: String, val fileName: String, val createdAt: String, val jobRole: String = "", val extractedText: String = "") {
    /** 목록 보조 줄: 등록일과 지원 직무. */
    val subtitle: String get() = listOf(createdAt, jobRole).filter { it.isNotBlank() }.joinToString(" · ")
}

/** 서버 제한: 이력서는 최대 5개, PDF 5MB·20쪽까지. [loading]은 목록을 불러오는 중, [error]는 마지막 실패 이유(한국어). */
data class ResumeUiState(
    val resumes: List<ResumeItem> = emptyList(),
    val userName: String = "",
    val loading: Boolean = false,
    val uploading: Boolean = false,
    val deletingId: String? = null,
    val error: String? = null,
) {
    val canUpload: Boolean get() = !uploading

    companion object {
        const val MAX_RESUMES = moe.misakachan.chapssalddeok.domain.resume.MAX_RESUMES
    }
}

data class ResumeActions(
    val onUpload: () -> Unit = {},
    val onDelete: (ResumeItem) -> Unit = {},
    val onRetry: () -> Unit = {},
    val onNavigate: (AppNavDestination) -> Unit = {},
)

/**
 * 이력서 목록과 [ResumeViewModel]을 잇는다. 화면이 다시 보일 때마다 새로 불러오고,
 * 삭제는 확인창을 거친다. [onRegister]는 개수 제한을 통과했을 때만 불린다.
 */
@Composable
fun ResumeRoute(
    onRegister: () -> Unit,
    onNavigate: (AppNavDestination) -> Unit,
    viewModel: ResumeViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var deleting by remember { mutableStateOf<ResumeItem?>(null) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }
    deleting?.let { item ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("이력서를 삭제할까요?") },
            text = { Text(item.fileName) },
            dismissButton = { AppButton("유지하기", { deleting = null }, variant = AppButtonVariant.Text) },
            confirmButton = { AppButton("삭제", { deleting = null; viewModel.delete(item) }) },
        )
    }
    ResumeScreen(
        state,
        ResumeActions(
            onUpload = { if (viewModel.requestUpload()) onRegister() },
            onDelete = { deleting = it },
            onRetry = viewModel::refresh,
            onNavigate = onNavigate,
        ),
    )
}

/** 화면 종류에 맞는 이력서 화면을 고른다. 태블릿·폰은 파일이 따로이고 같은 상태와 동작을 받는다. */
@Composable
fun ResumeScreen(state: ResumeUiState, actions: ResumeActions = ResumeActions()) {
    when (AppTheme.formFactor) {
        AppFormFactor.Tablet -> ResumeTabletScreen(state, actions)
        AppFormFactor.Phone -> ResumePhoneScreen(state, actions)
    }
}

// 프리뷰·디버그(FigmaStates) 전용 예시 데이터. 운영 경로에서는 쓰지 않는다.
internal val sampleResumeState = ResumeUiState(
    resumes = listOf(
        ResumeItem("1", "김건우_안드로이드_이력서.pdf", "10.24 등록"),
        ResumeItem("2", "백엔드_이력서.pdf", "11.02 등록"),
    ),
    userName = "건우",
)

internal val emptyResumeState = ResumeUiState(userName = "건우")
