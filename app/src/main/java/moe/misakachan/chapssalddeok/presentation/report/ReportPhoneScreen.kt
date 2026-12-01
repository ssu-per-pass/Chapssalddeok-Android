package moe.misakachan.chapssalddeok.presentation.report

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.component.AppCard
import moe.misakachan.chapssalddeok.ui.component.AppCardHeader
import moe.misakachan.chapssalddeok.ui.component.AppCardStyle
import moe.misakachan.chapssalddeok.ui.component.AppFeedbackCard
import moe.misakachan.chapssalddeok.ui.component.AppMetricCard
import moe.misakachan.chapssalddeok.ui.component.AppPage
import moe.misakachan.chapssalddeok.ui.component.AppPageHeader
import moe.misakachan.chapssalddeok.ui.component.AppQuestionRow
import moe.misakachan.chapssalddeok.ui.component.AppQuoteBox
import moe.misakachan.chapssalddeok.ui.component.AppTone
import moe.misakachan.chapssalddeok.ui.component.MetricRow
import moe.misakachan.chapssalddeok.ui.component.VerdictBadge
import moe.misakachan.chapssalddeok.ui.component.layout.AppNavDestination
import moe.misakachan.chapssalddeok.ui.component.layout.PhoneNavigationShell
import moe.misakachan.chapssalddeok.ui.preview.PreviewPhone
import moe.misakachan.chapssalddeok.ui.preview.PhonePreviewFrame
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

/**
 * 폰 리포트: 판정 요약, 지표(2열), 질문별 피드백 목록과 선택한 질문 상세를 세로로 쌓는다.
 * 폰용 시안이 아직 없어서 태블릿 시안을 1열로 재배치한 임시 구성이다.
 */
@Composable
fun ReportPhoneScreen(state: ReportUiState, actions: ReportActions) {
    ReportExperience(state, actions)
}

@PreviewPhone
@Composable
private fun ReportPhonePreview() {
    ChapssalddeokTheme(AppFormFactor.Phone) { PhonePreviewFrame { ReportPhoneScreen(sampleReportState, ReportActions()) } }
}

@PreviewPhone
@Composable
private fun ReportPhoneFailPreview() {
    ChapssalddeokTheme(AppFormFactor.Phone) { PhonePreviewFrame { ReportPhoneScreen(failReportState, ReportActions()) } }
}
