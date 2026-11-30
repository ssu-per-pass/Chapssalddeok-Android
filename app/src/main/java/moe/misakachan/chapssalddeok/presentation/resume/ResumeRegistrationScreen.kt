package moe.misakachan.chapssalddeok.presentation.resume

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import moe.misakachan.chapssalddeok.ui.component.*
import moe.misakachan.chapssalddeok.ui.component.layout.*
import moe.misakachan.chapssalddeok.ui.theme.*
import org.koin.androidx.compose.koinViewModel

/** 등록 화면이 부르는 동작. */
data class ResumeRegistrationActions(
    val onPickFile: () -> Unit = {},
    val onJobRoleChange: (String) -> Unit = {},
    val onUpload: () -> Unit = {},
    val onConfirm: () -> Unit = {},
    val onBackStep: () -> Unit = {},
    val onChangeFile: () -> Unit = {},
    val onFinish: () -> Unit = {},
    val onExit: () -> Unit = {},
    val onNavigate: (AppNavDestination) -> Unit = {},
)

/**
 * 이력서 등록과 [ResumeRegistrationViewModel]을 잇는다. PDF는 시스템 문서 선택기(SAF)로 고르고,
 * [onFinish]에는 등록된 이력서 id와 확정한 직무를 넘긴다.
 */
@Composable
fun ResumeRegistrationRoute(
    onNavigate: (AppNavDestination) -> Unit,
    onBack: () -> Unit,
    onFinish: (resumeId: String, jobRole: String) -> Unit,
    viewModel: ResumeRegistrationViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { viewModel.onFilePicked(it.toString()) }
    }
    ResumeRegistrationScreen(
        state,
        ResumeRegistrationActions(
            onPickFile = { picker.launch(arrayOf("application/pdf")) },
            onJobRoleChange = viewModel::onJobRoleChange,
            onUpload = viewModel::upload,
            onConfirm = viewModel::confirm,
            onBackStep = viewModel::back,
            onChangeFile = viewModel::changeFile,
            onFinish = { state.resumeId?.let { onFinish(it, state.jobRole.trim()) } },
            onExit = onBack,
            onNavigate = onNavigate,
        ),
    )
}

private fun formatSize(bytes: Long?): String? = bytes?.let {
    if (it >= 1024 * 1024) "%.1fMB".format(it / 1024.0 / 1024.0) else "${maxOf(1L, it / 1024)}KB"
}

private fun ResumeRegistrationUiState.fileMeta() = listOfNotNull(fileName.ifBlank { null }, formatSize(fileSize)).joinToString(" · ")

/** 서버가 읽은 글. 길면 안에서 스크롤한다. */
@Composable
private fun ExtractedTextBox(text: String, maxHeight: Dp) {
    Box(
        Modifier.fillMaxWidth().heightIn(max = maxHeight).background(AppTheme.colors.surfaceSoft, RoundedCornerShape(12.dp))
            .verticalScroll(rememberScrollState()).padding(16.dp),
    ) {
        Text(text.ifBlank { "읽은 내용이 없어요." }, style = AppTheme.typography.body, color = AppTheme.colors.textBody)
    }
}

/** 올리고 읽는 동안 보이는 안내. 서버 추출이 오래 걸릴 수 있다. */
@Composable
private fun ProgressNote(text: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        AppLoadingIndicator(size = 20.dp)
        Text(text, style = AppTheme.typography.bodySmall, color = AppTheme.colors.textSecondary)
    }
}

private const val UPLOADING_NOTE = "이력서를 올리고 내용을 읽는 중이에요. 조금 걸릴 수 있어요."

/** 폰·태블릿 공용 등록 마법사(PDF 고르기 → 추출 내용 확인 → 완료). 상태는 밖에서 받는 무상태 화면이다. */
@Composable
fun ResumeRegistrationScreen(
    state: ResumeRegistrationUiState,
    actions: ResumeRegistrationActions = ResumeRegistrationActions(),
    showSteps: Boolean = true,
) {
    val step = state.step
    val primaryAction = when (step) { 3 -> actions.onFinish; 2 -> actions.onConfirm; else -> actions.onUpload }
    val primaryEnabled = when (step) { 3 -> true; 2 -> !state.saving; 1 -> !state.uploading && state.jobRole.isNotBlank(); else -> false }
    if (AppTheme.formFactor == AppFormFactor.Phone) {
        val goBack = { if (step == RegistrationStep.REVIEW) actions.onBackStep() else actions.onExit() }
        BackHandler(step == RegistrationStep.REVIEW, goBack)
        PhoneTaskScreen(
            title = when (step) { 2 -> "추출 내용 확인"; 3 -> "등록 완료"; else -> "이력서 등록" },
            onBack = goBack,
            step = if (step < 2) 0 else step,
            footer = {
                AppButton(
                    when (step) { 3 -> "면접 준비하기"; 2 -> "이력서 등록하기"; else -> "내용 확인하기" },
                    primaryAction, enabled = primaryEnabled, loading = state.busy != null,
                )
            },
        ) {
            if (step == 3) {
                AppInfoBanner("이 이력서를 선택해 모의면접을 준비할 수 있어요.", title = "이력서를 등록했어요", tone = AppTone.Success)
                Text(state.fileName, style = AppTheme.typography.title, color = AppTheme.colors.textPrimary)
                if (state.jobRole.isNotBlank()) Text(state.jobRole, style = AppTheme.typography.body, color = AppTheme.colors.textSecondary)
            } else {
                Text(if (step == 2) "2/3 · 읽은 내용을 확인하세요." else "1/3 · PDF 선택",
                    style = AppTheme.typography.bodyStrong, color = AppTheme.colors.textPrimary)
                state.error?.let { AppInfoBanner(it, tone = AppTone.Error) }
                if (step > 0) Text(state.fileMeta(), style = AppTheme.typography.body)
                if (step < 2) {
                    AppButton(if (step == 0) "PDF 파일 선택" else "파일 변경", actions.onPickFile,
                        enabled = !state.uploading, variant = AppButtonVariant.Secondary)
                }
                if (step > 0) {
                    AppTextField(state.jobRole, actions.onJobRoleChange, label = "지원 직무", placeholder = "예: 안드로이드 개발",
                        enabled = state.busy == null)
                }
                if (step == 2) {
                    Text("추출된 내용", style = AppTheme.typography.label)
                    ExtractedTextBox(state.extractedText, 320.dp)
                    AppButton("파일 변경", actions.onChangeFile, enabled = !state.saving, variant = AppButtonVariant.Secondary)
                } else if (step == 0) {
                    Text("텍스트를 선택할 수 있는 PDF만 읽을 수 있어요. 5MB·20쪽까지 올릴 수 있어요.", style = AppTheme.typography.bodySmall)
                }
                if (state.uploading) ProgressNote(UPLOADING_NOTE)
            }
        }
        return
    }
    BackHandler(step == RegistrationStep.REVIEW) { actions.onBackStep() }
    AppNavigationShell(AppNavDestination.Resume, actions.onNavigate, sidebarFooter = { StandardSidebarFooter(state.userName) }) {
        AppPage(scrollKey = if (step < 2) 0 else step) {
            AppPageHeader(
                title = when (step) { 2 -> "AI가 읽은 내용을 확인해주세요"; 3 -> "이력서 등록이 완료됐어요"; else -> "나를 소개할 이력서를 등록해보세요" },
                eyebrow = "MY RESUMES",
                subtitle = if (step == 2) "잘못 읽힌 부분이 많으면 다른 PDF로 다시 올려 보세요." else "지원할 때 제출한 이력서로, 내 경험에 맞는 면접 질문을 준비해요.",
                trailing = { AppBadge(if (step == 3) "등록 완료" else "이력서 등록") })
            if (showSteps && step < 3) Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                listOf("PDF 업로드", "추출 내용 확인", "등록 완료").forEachIndexed { i, label ->
                    AppBadge("${if (i == 0 && step == 2) "✓" else (i + 1).toString()}  $label",
                        tone = if (i == if (step == 2) 1 else 0) AppTone.Primary else AppTone.Neutral)
                }
            }
            val left: @Composable () -> Unit = {
                AppCard(spacing = 18.dp) {
                    AppCardHeader(if (step == 2) "원본 이력서" else "이력서 PDF", trailing = {
                        if (step == 2) AppButton("파일 변경", actions.onChangeFile, enabled = !state.saving, variant = AppButtonVariant.Text, fullWidth = false)
                    })
                    if (step == 2) {
                        Text(state.fileMeta(), style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
                        Text("✓ 텍스트 추출 완료", style = AppTheme.typography.caption, color = AppTheme.colors.success)
                    } else {
                        Text(if (step == 3) "이력서가 안전하게 등록됐어요." else "텍스트를 선택할 수 있는 PDF를 준비해주세요.", style = AppTheme.typography.bodySmall, color = AppTheme.colors.textSecondary)
                        if (step < 2 && state.error != null) {
                            AppFileDropzone(
                                "이력서를 올릴 수 없어요", state = AppDropzoneState.Error, description = state.error,
                                actionLabel = "다른 파일 선택", onAction = actions.onPickFile)
                        } else {
                            AppFileDropzone(
                                if (step == 0) "면접의 시작, 내 이력서 한 장" else "이력서 업로드 완료",
                                state = if (step == 0) AppDropzoneState.Empty else AppDropzoneState.Uploaded,
                                description = if (step == 0) "기기에 저장된 PDF 파일을 선택해주세요." else state.fileName,
                                actionLabel = if (step == 0) "PDF 파일 선택하기" else if (step == 1) "파일 변경" else null,
                                onAction = actions.onPickFile,
                                meta = if (step == 0) "PDF 형식 · 5MB·20쪽 이하" else formatSize(state.fileSize))
                        }
                        if (state.uploading) ProgressNote(UPLOADING_NOTE)
                        Text("업로드 전에 확인해주세요", style = AppTheme.typography.bodyStrong, color = AppTheme.colors.textPrimary)
                        Text("스캔·이미지 PDF는 내용을 읽을 수 없어요.\n원본 PDF는 저장하지 않고 읽은 글만 저장해요.", style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
                    }
                }
            }
            val right: @Composable () -> Unit = {
                AppCard(spacing = 18.dp) {
                    AppCardHeader(if (step == 2) "추출된 내용" else if (step == 3) "등록한 면접 정보" else "어떤 면접을 준비하시나요?")
                    if (step >= 2) state.error?.let { AppInfoBanner(it, tone = AppTone.Error) }
                    AppTextField(state.jobRole, actions.onJobRoleChange, label = "지원 직무", placeholder = "지원 직무를 입력해주세요",
                        readOnly = step == 3, enabled = state.busy == null)
                    if (step == 2) {
                        AppInfoBanner("원본과 비교해 잘못 읽힌 곳이 없는지 확인해주세요.", tone = AppTone.Primary, icon = AppIcons.Check)
                        ExtractedTextBox(state.extractedText, 360.dp)
                    } else if (step < 2) {
                        AppInfoBanner("주소·연락처 등 면접에 필요 없는 정보는 가린 뒤 업로드해도 괜찮아요.", title = "필요한 경험만 담아도 충분해요")
                    }
                }
            }
            if (AppTheme.formFactor == AppFormFactor.Tablet) Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Box(Modifier.weight(if (step == 2) .65f else 1.75f)) { left() }
                Box(Modifier.weight(if (step == 2) 1.5f else 1f)) { right() }
            } else { left(); right() }
            AppInfoBanner(if (step == 3) "이력서 등록이 완료됐어요. 이제 면접을 시작할 수 있어요." else "지원 직무는 나중에 면접을 설정할 때도 바꿀 수 있어요.",
                title = "이력서는 내 이력서에서 언제든 삭제할 수 있어요.")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AppButton(if (step == 2) "이전" else "취소", { if (step == 2) actions.onBackStep() else actions.onExit() },
                    Modifier.weight(1f), enabled = state.busy == null, variant = AppButtonVariant.Secondary)
                AppButton(when (step) { 3 -> "면접 시작하기"; 2 -> "이력서 등록하기"; else -> "내용 확인하기" },
                    primaryAction, Modifier.weight(2f), enabled = primaryEnabled, loading = state.busy != null)
            }
        }
    }
}

/** 디자인 확인용 정적 상태. 단계 번호에 맞는 샘플 값을 채운다. */
internal fun sampleRegistrationState(step: Int) = ResumeRegistrationUiState(
    step = step,
    fileName = if (step > 0) "김건우_안드로이드_이력서.pdf" else "",
    fileSize = if (step > 0) 1_240_000L else null,
    jobRole = if (step > 0) "안드로이드 개발" else "",
    extractedText = if (step == 2) "면접 리허설\nAndroid 앱 개발 · 2026.10 – 진행 중\n• Kotlin과 Jetpack Compose로 주요 화면 구현\n• Room 기반 면접 기록 저장 및 조회 기능 개발" else "",
    userName = "건우",
)
