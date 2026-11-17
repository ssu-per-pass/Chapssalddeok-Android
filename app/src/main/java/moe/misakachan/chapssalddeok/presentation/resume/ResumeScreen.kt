package moe.misakachan.chapssalddeok.presentation.resume

import androidx.compose.runtime.Composable
import moe.misakachan.chapssalddeok.ui.component.AppButton
import moe.misakachan.chapssalddeok.ui.component.AppCard
import moe.misakachan.chapssalddeok.ui.component.AppScaffold
import moe.misakachan.chapssalddeok.ui.component.AppSecondaryButton
import moe.misakachan.chapssalddeok.ui.component.BodyText
import moe.misakachan.chapssalddeok.ui.component.EmptyState
import moe.misakachan.chapssalddeok.ui.preview.TabletPhonePreview
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

data class ResumeItem(val id: String, val fileName: String, val createdAt: String)

data class ResumeUiState(val resumes: List<ResumeItem> = emptyList())

/** 서버 제한: 이력서는 최대 5개, PDF 5MB·20쪽까지. */
@Composable
fun ResumeScreen(
    state: ResumeUiState,
    onBack: () -> Unit,
    onUpload: () -> Unit,
    onDelete: (ResumeItem) -> Unit,
) {
    AppScaffold(title = "내 이력서", onBack = onBack) {
        AppButton("PDF 이력서 올리기", onUpload, enabled = state.resumes.size < 5)
        if (state.resumes.isEmpty()) {
            EmptyState("아직 올린 이력서가 없습니다.")
        }
        state.resumes.forEach { item ->
            AppCard {
                BodyText(item.fileName)
                BodyText(item.createdAt)
                AppSecondaryButton("삭제", { onDelete(item) })
            }
        }
    }
}

@TabletPhonePreview
@Composable
private fun ResumeScreenPreview() {
    ChapssalddeokTheme {
        ResumeScreen(
            ResumeUiState(listOf(ResumeItem("1", "백엔드_이력서.pdf", "2026-11-10"))),
            onBack = {}, onUpload = {}, onDelete = {},
        )
    }
}
