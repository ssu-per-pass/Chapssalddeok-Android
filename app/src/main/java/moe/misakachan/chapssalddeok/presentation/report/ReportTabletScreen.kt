package moe.misakachan.chapssalddeok.presentation.report

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.component.AppBadge
import moe.misakachan.chapssalddeok.ui.component.AppCard
import moe.misakachan.chapssalddeok.ui.component.AppCardHeader
import moe.misakachan.chapssalddeok.ui.component.AppCardStyle
import moe.misakachan.chapssalddeok.ui.component.AppFeedbackCard
import moe.misakachan.chapssalddeok.ui.component.AppInfoBanner
import moe.misakachan.chapssalddeok.ui.component.AppMetricCard
import moe.misakachan.chapssalddeok.ui.component.AppPage
import moe.misakachan.chapssalddeok.ui.component.AppPageHeader
import moe.misakachan.chapssalddeok.ui.component.AppQuestionRow
import moe.misakachan.chapssalddeok.ui.component.AppQuoteBox
import moe.misakachan.chapssalddeok.ui.component.AppTone
import moe.misakachan.chapssalddeok.ui.component.MetricRow
import moe.misakachan.chapssalddeok.ui.component.VerdictBadge
import moe.misakachan.chapssalddeok.ui.component.layout.AppNavDestination
import moe.misakachan.chapssalddeok.ui.component.layout.StandardSidebarFooter
import moe.misakachan.chapssalddeok.ui.component.layout.TabletNavigationShell
import moe.misakachan.chapssalddeok.ui.preview.PreviewTablet
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

/** 태블릿·폴더블 리포트: 판정 요약, 지표 한 줄, 질문별 피드백(왼쪽)과 선택한 질문 상세(오른쪽). 디자인 `A-F01`·`A-F02`를 따른다. */
@Composable
fun ReportTabletScreen(state: ReportUiState, actions: ReportActions) {
    ReportExperience(state, actions)
}

@PreviewTablet
@Composable
private fun ReportTabletPreview() {
    ChapssalddeokTheme(AppFormFactor.Tablet) { ReportTabletScreen(sampleReportState, ReportActions()) }
}

@PreviewTablet
@Composable
private fun ReportTabletFailPreview() {
    ChapssalddeokTheme(AppFormFactor.Tablet) { ReportTabletScreen(failReportState, ReportActions()) }
}
