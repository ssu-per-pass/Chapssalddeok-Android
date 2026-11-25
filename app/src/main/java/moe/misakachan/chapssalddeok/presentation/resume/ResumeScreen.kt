package moe.misakachan.chapssalddeok.presentation.resume

import androidx.compose.runtime.Composable
import moe.misakachan.chapssalddeok.ui.component.layout.AppNavDestination
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

data class ResumeItem(val id: String, val fileName: String, val createdAt: String, val jobRole: String = "", val extractedText: String = "")

/** 서버 제한: 이력서는 최대 5개, PDF 5MB·20쪽까지. */
data class ResumeUiState(
    val resumes: List<ResumeItem> = emptyList(),
    val userName: String = "",
    val uploading: Boolean = false,
    val error: String? = null,
) {
    val canUpload: Boolean get() = resumes.size < MAX_RESUMES && !uploading

    companion object {
        const val MAX_RESUMES = 5
    }
}

data class ResumeActions(
    val onUpload: () -> Unit = {},
    val onDelete: (ResumeItem) -> Unit = {},
    val onNavigate: (AppNavDestination) -> Unit = {},
)

/** 화면 종류에 맞는 이력서 화면을 고른다. 태블릿·폰은 파일이 따로이고 같은 상태와 동작을 받는다. */
@Composable
fun ResumeScreen(state: ResumeUiState, actions: ResumeActions = ResumeActions()) {
    when (AppTheme.formFactor) {
        AppFormFactor.Tablet -> ResumeTabletScreen(state, actions)
        AppFormFactor.Phone -> ResumePhoneScreen(state, actions)
    }
}

internal val sampleResumeState = ResumeUiState(
    resumes = listOf(
        ResumeItem("1", "김건우_안드로이드_이력서.pdf", "10.24 등록"),
        ResumeItem("2", "백엔드_이력서.pdf", "11.02 등록"),
    ),
    userName = "건우",
)

internal val emptyResumeState = ResumeUiState(userName = "건우")
