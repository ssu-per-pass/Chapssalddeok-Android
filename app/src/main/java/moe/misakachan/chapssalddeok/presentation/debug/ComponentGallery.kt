package moe.misakachan.chapssalddeok.presentation.debug

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import moe.misakachan.chapssalddeok.domain.phone.ScheduleAlarms
import org.koin.compose.koinInject
import java.time.Instant
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.component.AppBadge
import moe.misakachan.chapssalddeok.ui.component.AppBadgeShape
import moe.misakachan.chapssalddeok.ui.component.AppButton
import moe.misakachan.chapssalddeok.ui.component.AppButtonSize
import moe.misakachan.chapssalddeok.ui.component.AppButtonVariant
import moe.misakachan.chapssalddeok.ui.component.AppCard
import moe.misakachan.chapssalddeok.ui.component.AppCardHeader
import moe.misakachan.chapssalddeok.ui.component.AppCardStyle
import moe.misakachan.chapssalddeok.ui.component.AppCheckboxRow
import moe.misakachan.chapssalddeok.ui.component.AppDropdown
import moe.misakachan.chapssalddeok.ui.component.AppDropdownOption
import moe.misakachan.chapssalddeok.ui.component.AppDropzoneState
import moe.misakachan.chapssalddeok.ui.component.AppFeedbackCard
import moe.misakachan.chapssalddeok.ui.component.AppFieldStyle
import moe.misakachan.chapssalddeok.ui.component.AppFileDropzone
import moe.misakachan.chapssalddeok.ui.component.AppIcons
import moe.misakachan.chapssalddeok.ui.component.AppInfoBanner
import moe.misakachan.chapssalddeok.ui.component.AppInterviewControlBar
import moe.misakachan.chapssalddeok.ui.component.AppInterviewTopBar
import moe.misakachan.chapssalddeok.ui.component.AppLevelMeter
import moe.misakachan.chapssalddeok.ui.component.AppLogo
import moe.misakachan.chapssalddeok.ui.component.AppMascot
import moe.misakachan.chapssalddeok.ui.component.AppMetricCard
import moe.misakachan.chapssalddeok.ui.component.AppOptionCardGroup
import moe.misakachan.chapssalddeok.ui.component.AppOptionCardOption
import moe.misakachan.chapssalddeok.ui.component.AppPageHeader
import moe.misakachan.chapssalddeok.ui.component.AppProgressDots
import moe.misakachan.chapssalddeok.ui.component.AppQuestionRow
import moe.misakachan.chapssalddeok.ui.component.AppQuestionStage
import moe.misakachan.chapssalddeok.ui.component.AppQuoteBox
import moe.misakachan.chapssalddeok.ui.component.AppScaffold
import moe.misakachan.chapssalddeok.ui.component.AppSegmentedTabs
import moe.misakachan.chapssalddeok.ui.component.AppSkeletonLines
import moe.misakachan.chapssalddeok.ui.component.AppStepIndicator
import moe.misakachan.chapssalddeok.ui.component.AppSwitchRow
import moe.misakachan.chapssalddeok.ui.component.AppTabOption
import moe.misakachan.chapssalddeok.ui.component.AppTextField
import moe.misakachan.chapssalddeok.ui.component.AppTone
import moe.misakachan.chapssalddeok.ui.component.AppWaveform
import moe.misakachan.chapssalddeok.ui.component.AppCameraPreview
import moe.misakachan.chapssalddeok.ui.component.EmptyState
import moe.misakachan.chapssalddeok.ui.component.MascotFace
import moe.misakachan.chapssalddeok.ui.component.SectionTitle
import moe.misakachan.chapssalddeok.ui.component.VerdictBadge
import moe.misakachan.chapssalddeok.ui.component.layout.AppNavDestination
import moe.misakachan.chapssalddeok.ui.component.layout.AppNavigationShell
import moe.misakachan.chapssalddeok.ui.component.layout.AppSidebarPromoCard
import moe.misakachan.chapssalddeok.ui.component.layout.AppProfileCard
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme
import moe.misakachan.chapssalddeok.ui.theme.currentFormFactor

private enum class GalleryPage { Components, Shell }

/**
 * 디자인에서 뽑은 UI 컴포넌트를 한 화면에서 훑어보는 개발용 화면.
 * 위쪽 탭으로 폰/태블릿 크기와 '컴포넌트 / 내비게이션 틀'을 바꿔 가며 확인한다. UI 작업이 끝나면 지워도 된다.
 */
@Composable
fun ComponentGalleryScreen(onBack: () -> Unit, onDesignStates: () -> Unit = {}) {
    var chosen by remember { mutableStateOf<AppFormFactor?>(null) }
    val formFactor = chosen ?: currentFormFactor()
    var page by remember { mutableStateOf(GalleryPage.Components) }

    ChapssalddeokTheme(formFactor = formFactor) {
        if (page == GalleryPage.Shell) {
            ShellDemo(onBack = { page = GalleryPage.Components })
        } else {
            AppScaffold(title = "컴포넌트 갤러리", onBack = onBack) {
                AppSegmentedTabs(
                    listOf(AppTabOption(AppFormFactor.Tablet, "태블릿·폴더블"), AppTabOption(AppFormFactor.Phone, "폰")),
                    formFactor, { chosen = it },
                )
                AppButton("내비게이션 틀 보기(전체 화면)", { page = GalleryPage.Shell }, variant = AppButtonVariant.Soft)
                // 개발용: 10초 뒤 가짜 예약(debug-call)으로 전화를 울려 벨소리·전체 화면 전화 UI를 확인한다.
                val alarms: ScheduleAlarms = koinInject()
                AppButton("전화 벨 테스트 (10초 뒤)", { alarms.schedule("debug-call", Instant.now().plusSeconds(10)) }, variant = AppButtonVariant.Soft)
                AppButton("Figma 화면 상태 재현", onDesignStates)
                GalleryContent()
            }
        }
    }
}

@Composable
private fun ShellDemo(onBack: () -> Unit) {
    var selected by remember { mutableStateOf(AppNavDestination.Home) }
    AppNavigationShell(
        selected = selected,
        onSelect = { selected = it },
        onSettings = onBack,
        sidebarFooter = {
            AppSidebarPromoCard("면접 일정, 한눈에", "다가오는 면접 일정을 캘린더에서 확인하세요.", "캘린더 확인하기", onBack)
            AppProfileCard("건우", "취업 준비 중")
        },
    ) {
        moe.misakachan.chapssalddeok.ui.component.AppPage {
            AppPageHeader("나에게 맞는 면접을 준비해볼까요?", eyebrow = "INTERVIEW SETUP", subtitle = "선택: $selected")
            AppButton("컴포넌트 갤러리로 돌아가기", onBack, variant = AppButtonVariant.Secondary)
        }
    }
}

@Composable
private fun GalleryContent() {
    var text by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("안드로이드 개발") }
    var resume by remember { mutableStateOf<String?>("r1") }
    var minutes by remember { mutableStateOf<Int?>(10) }
    var mode by remember { mutableStateOf<String?>("practice") }
    var followUp by remember { mutableStateOf(true) }
    var agree by remember { mutableStateOf(false) }
    var tab by remember { mutableStateOf("video") }
    val resumes = listOf(
        AppDropdownOption("r1", "안드로이드 개발 지원용", "김건우_안드로이드_이력서.pdf · 10.24 등록", AppIcons.Document),
        AppDropdownOption("r2", "백엔드 개발 지원용", "백엔드_이력서.pdf · 11.02 등록", AppIcons.Document),
    )

    SectionTitle("브랜드·마스코트")
    AppLogo(showTagline = true)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        MascotFace.entries.take(7).forEach { AppMascot(it, width = 72.dp) }
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        VerdictBadge(pass = true)
        VerdictBadge(pass = false)
    }

    SectionTitle("버튼 (variant × size × 상태)")
    AppButton("로그인하고 시작하기", {})
    AppButton("회원가입", {}, variant = AppButtonVariant.Secondary)
    AppButton("질문 재생 중", {}, variant = AppButtonVariant.Soft)
    AppButton("일시정지", {}, variant = AppButtonVariant.Text)
    AppButton("내용 확인하기", {}, enabled = false)
    AppButton("불러오는 중", {}, loading = true)
    AppButton("녹음 테스트", {}, size = AppButtonSize.Small, fullWidth = false, leadingIcon = AppIcons.Mic)
    AppButton("자세히 보기", {}, variant = AppButtonVariant.Text, size = AppButtonSize.Small, fullWidth = false, trailingIcon = AppIcons.ChevronRight)

    SectionTitle("입력창")
    AppTextField(text, { text = it }, label = "이름", placeholder = "이름을 입력해주세요")
    AppTextField(password, { password = it }, label = "비밀번호", placeholder = "비밀번호를 입력해주세요", visualTransformation = PasswordVisualTransformation())
    AppTextField(role, { role = it }, label = "지원 직무", style = AppFieldStyle.Filled)
    AppTextField("abc", {}, label = "오류 상태", isError = true, supportingText = "형식이 올바르지 않아요.")

    SectionTitle("드롭다운")
    AppDropdown(resumes, resume, { resume = it }, label = "사용할 이력서")
    AppDropdown(resumes, null, {}, label = "미선택")

    SectionTitle("선택 카드 · 스위치 · 체크박스 · 탭")
    AppOptionCardGroup(
        listOf(AppOptionCardOption("real", "실전 모드", "음성 질문만 · 시간 표시 없음"), AppOptionCardOption("practice", "연습 모드", "음성 + 글씨 질문 · 시간 표시")),
        mode, { mode = it }, columns = 1,
    )
    AppOptionCardGroup(
        listOf(AppOptionCardOption(5, "5분", "약 질문 3개"), AppOptionCardOption(10, "10분", "약 질문 5개"), AppOptionCardOption(15, "15분", "약 질문 7개")),
        minutes, { minutes = it },
    )
    AppSwitchRow("꼬리질문으로 더 깊게 연습하기", followUp, { followUp = it }, description = "내 답변에 따라 최대 2단계까지 질문이 이어져요.")
    AppCheckboxRow("[필수] 이용약관 및 개인정보 수집·이용에 동의해요.", agree, { agree = it }, description = "계정 생성과 서비스 제공에 필요한 동의예요.")
    AppSegmentedTabs(
        listOf(AppTabOption("video", "영상 면접", AppIcons.Camera), AppTabOption("voice", "음성 면접", AppIcons.Mic)),
        tab, { tab = it },
    )

    SectionTitle("배지")
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AppBadge("이력서 맞춤 질문")
        AppBadge("준비 완료", tone = AppTone.Success)
        AppBadge("좋아요", tone = AppTone.Warning, shape = AppBadgeShape.Pill)
        AppBadge("보완해봐요", tone = AppTone.Error, shape = AppBadgeShape.Pill)
        AppBadge("예약됨", tone = AppTone.Primary, shape = AppBadgeShape.Pill)
        AppBadge("신입", tone = AppTone.Neutral)
        AppBadge("안내", tone = AppTone.Info)
    }

    SectionTitle("카드 · 안내 · 지표 · 피드백")
    AppCard {
        AppCardHeader("면접 조건", trailing = { AppBadge("이력서 맞춤 질문") })
        AppInfoBanner("연습 모드에서는 질문 글씨, 시간, 일시정지를 사용할 수 있어요.", icon = AppIcons.Mic)
    }
    AppCard(style = AppCardStyle.Highlight) { AppCardHeader("강조 카드") }
    AppInfoBanner("조용한 곳에서 태블릿을 고정하고 시작해주세요.", tone = AppTone.Primary)
    AppMetricCard("간투사", "7", unit = "회", delta = "지난번보다 3회 감소", caption = "아음 등 인식된 표현")
    AppMetricCard("평균 답변 시간", "1:24", unit = "분:초", caption = "질문당 평균")
    FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AppFeedbackCard("잘한 점", "문제 해결을 위한 협업과 테스트 과정을 언급했어요.", tone = AppTone.Success)
        AppFeedbackCard("보완할 점", "'팀'의 행동에서 한 걸음 더 나아가, 본인이 내린 결정을 말해보세요.", tone = AppTone.Warning)
    }
    AppQuoteBox("팀원들과 논의해서 구조를 바꿨고, 테스트하면서 문제를 해결했습니다.", label = "내 답변 · 00:36~00:52")
    AppQuestionRow(1, "자기소개", "완벽해요")
    AppQuestionRow(2, "어려웠던 문제와 해결 과정", "보완해봐요", badgeTone = AppTone.Error, selected = true)

    SectionTitle("단계 · 파일 · 진행 표시")
    AppStepIndicator(listOf("PDF 업로드", "추출 내용 확인", "등록 완료"), current = 1)
    AppFileDropzone("이력서 업로드 완료", description = "김건우_안드로이드_이력서.pdf", actionLabel = "파일 변경", meta = "PDF · 2페이지", state = AppDropzoneState.Uploaded)
    AppFileDropzone("파일을 읽을 수 없어요", description = "다른 PDF를 선택해주세요.", actionLabel = "다시 선택", state = AppDropzoneState.Error)
    AppLevelMeter(0.6f)
    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        AppWaveform()
        AppProgressDots(10, 3)
    }
    AppSkeletonLines(3)
    EmptyState("아직 면접 기록이 없어요.", title = "처음이시군요")

    SectionTitle("면접 화면 부품")
    AppInterviewTopBar("연습 모드 · 안드로이드 개발", "기본 질문 02 / 05", timerText = "05:00", onExit = {})
    AppQuestionStage(
        "앱 개발 과정에서 가장 어려웠던 문제는 무엇이고, 어떻게 해결했나요?",
        speaker = "AI 면접관이 질문하고 있어요", category = "프로젝트 경험", hint = "내 이력서의 '면접 리허설' 프로젝트 기반 질문",
        indicator = { AppWaveform() },
    )
    AppCameraPreview(label = "내 화면", status = "카메라 켜짐", guide = true, message = "얼굴과 어깨가 화면에 보이도록 맞춰주세요")
    AppInterviewControlBar("질문을 듣고 있어요", statusDescription = "질문 재생 중에는 답변을 녹음하지 않아요.", primaryLabel = "질문 재생 중", primaryEnabled = false)
    AppInterviewControlBar(
        "답변 녹음 중 01:24", statusDescription = "말을 마쳤다면 답변 완료를 눌러주세요.", recording = true,
        secondaryLabel = "일시정지", primaryLabel = "답변 완료",
    )
}

@Preview(widthDp = 1100, heightDp = 1500, showBackground = true)
@Composable
private fun GalleryTabletPreview() {
    ChapssalddeokTheme(formFactor = AppFormFactor.Tablet) { Column(Modifier.fillMaxWidth()) { GalleryContent() } }
}

@Preview(widthDp = 390, heightDp = 2400, showBackground = true)
@Composable
private fun GalleryPhonePreview() {
    ChapssalddeokTheme(formFactor = AppFormFactor.Phone) { Column(Modifier.fillMaxWidth()) { GalleryContent() } }
}
