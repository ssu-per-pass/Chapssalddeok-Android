package moe.misakachan.chapssalddeok.presentation.interview

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import moe.misakachan.chapssalddeok.presentation.resume.ResumeItem
import moe.misakachan.chapssalddeok.ui.component.AppButton
import moe.misakachan.chapssalddeok.ui.component.AppCard
import moe.misakachan.chapssalddeok.ui.component.AppScaffold
import moe.misakachan.chapssalddeok.ui.component.EmptyState
import moe.misakachan.chapssalddeok.ui.component.SectionTitle
import moe.misakachan.chapssalddeok.ui.preview.TabletPhonePreview
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

data class InterviewSetupUiState(
    val resumes: List<ResumeItem> = emptyList(),
    val selectedResumeId: String? = null,
    val jobRole: String = "",
)

/** 면접 시작 전 이력서와 직무를 고르는 화면. 전화 면접 예약에서도 같은 입력을 쓴다. */
@Composable
fun InterviewSetupScreen(
    state: InterviewSetupUiState,
    onBack: () -> Unit,
    onSelectResume: (ResumeItem) -> Unit,
    onJobRoleChange: (String) -> Unit,
    onStart: () -> Unit,
) {
    AppScaffold(title = "모의 면접 준비", onBack = onBack) {
        SectionTitle("이력서 선택")
        if (state.resumes.isEmpty()) EmptyState("이력서를 먼저 올려 주세요.")
        state.resumes.forEach { item ->
            AppCard(onClick = { onSelectResume(item) }) {
                androidx.compose.foundation.layout.Row {
                    RadioButton(selected = item.id == state.selectedResumeId, onClick = { onSelectResume(item) })
                    Text(item.fileName)
                }
            }
        }
        SectionTitle("지원 직무")
        OutlinedTextField(
            value = state.jobRole,
            onValueChange = onJobRoleChange,
            label = { Text("예: 백엔드 개발자") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        AppButton("면접 시작", onStart, enabled = state.selectedResumeId != null)
    }
}

@TabletPhonePreview
@Composable
private fun InterviewSetupPreview() {
    ChapssalddeokTheme {
        InterviewSetupScreen(
            InterviewSetupUiState(listOf(ResumeItem("1", "백엔드_이력서.pdf", "2026-11-10")), "1", "백엔드 개발자"),
            onBack = {}, onSelectResume = {}, onJobRoleChange = {}, onStart = {},
        )
    }
}
