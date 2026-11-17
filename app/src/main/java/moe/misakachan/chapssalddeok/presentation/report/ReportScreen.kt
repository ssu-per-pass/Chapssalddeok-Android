package moe.misakachan.chapssalddeok.presentation.report

import androidx.compose.runtime.Composable
import moe.misakachan.chapssalddeok.ui.component.AppCard
import moe.misakachan.chapssalddeok.ui.component.AppScaffold
import moe.misakachan.chapssalddeok.ui.component.BodyText
import moe.misakachan.chapssalddeok.ui.component.MetricRow
import moe.misakachan.chapssalddeok.ui.component.SectionTitle
import moe.misakachan.chapssalddeok.ui.component.VerdictBadge
import moe.misakachan.chapssalddeok.ui.preview.TabletPhonePreview
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

/** 서버 리포트 응답(docs/api.md)을 화면용으로 옮긴 모양. 값이 없는 지표는 목록에서 빠진다. */
data class ReportUiState(
    val pass: Boolean,
    val overallScore: Int,
    val summary: String,
    val strengths: List<String> = emptyList(),
    val improvements: List<String> = emptyList(),
    val speechMetrics: List<Pair<String, String>> = emptyList(),
    val ncsScores: List<Pair<String, Int>> = emptyList(),
    val contentEvaluated: Boolean = true,
)

@Composable
fun ReportScreen(state: ReportUiState, onBack: () -> Unit) {
    AppScaffold(title = "면접 리포트", onBack = onBack) {
        VerdictBadge(state.pass)
        BodyText("종합 ${state.overallScore}점")
        if (!state.contentEvaluated) BodyText("내용 평가 없이 말하기·태도 점수만으로 만든 리포트입니다.")
        AppCard { BodyText(state.summary) }

        SectionTitle("잘한 점")
        state.strengths.forEach { BodyText("• $it") }
        SectionTitle("개선할 점")
        state.improvements.forEach { BodyText("• $it") }

        SectionTitle("말하기·태도 지표")
        AppCard { state.speechMetrics.forEach { (label, value) -> MetricRow(label, value) } }

        if (state.ncsScores.isNotEmpty()) {
            SectionTitle("NCS 직업기초능력")
            AppCard { state.ncsScores.forEach { (label, score) -> MetricRow(label, "$score") } }
        }
    }
}

@TabletPhonePreview
@Composable
private fun ReportScreenPreview() {
    ChapssalddeokTheme {
        ReportScreen(
            ReportUiState(
                pass = true, overallScore = 77, summary = "논리적으로 답했으나 간투사가 많았습니다.",
                strengths = listOf("구체적인 사례"), improvements = listOf("'음', '어' 줄이기"),
                speechMetrics = listOf("말 속도" to "312 음절/분", "간투사" to "6회", "정면 응시" to "82%"),
                ncsScores = listOf("의사소통" to 80, "문제해결" to 75),
            ),
            onBack = {},
        )
    }
}
