package moe.misakachan.chapssalddeok.presentation.resume

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.R
import moe.misakachan.chapssalddeok.ui.component.*
import moe.misakachan.chapssalddeok.ui.component.layout.*
import moe.misakachan.chapssalddeok.ui.theme.*

/** Shared production wizard for the two upload alternatives and extraction review. */
@Composable
fun ResumeRegistrationScreen(
    onNavigate: (AppNavDestination) -> Unit,
    onBack: () -> Unit,
    onRegister: (String, String, String) -> Unit,
    onStart: () -> Unit,
    initialStep: Int = 0,
    showSteps: Boolean = true,
    userName: String = "건우",
) {
    var step by rememberSaveable { mutableIntStateOf(initialStep) }
    var name by rememberSaveable { mutableStateOf(if (initialStep > 0) "안드로이드 개발 지원용" else "") }
    var role by rememberSaveable { mutableStateOf(if (initialStep > 0) "안드로이드 개발" else "") }
    var career by rememberSaveable { mutableStateOf("신입·인턴") }
    var summary by rememberSaveable { mutableStateOf("면접 리허설\nAndroid 앱 개발 · 2026.10 – 진행 중\n• Kotlin과 Jetpack Compose로 주요 화면 구현\n• Room 기반 면접 기록 저장 및 조회 기능 개발\n• API 연동 규격 정리 및 기능 테스트 진행") }
    if (AppTheme.formFactor == AppFormFactor.Phone) {
        var preview by rememberSaveable { mutableStateOf(false) }
        val goBack = { if (step == 2) step = 1 else onBack() }
        BackHandler(step == 2, goBack)
        if (preview) androidx.compose.material3.AlertDialog(
            onDismissRequest = { preview = false },
            title = { Text("샘플 PDF 미리보기") },
            text = { AppIllustration(R.drawable.figma_pdf_preview, Modifier.fillMaxWidth().height(320.dp)) },
            confirmButton = { AppButton("닫기", { preview = false }) },
        )
        PhoneTaskScreen(
            title = when (step) { 2 -> "추출 내용 확인"; 3 -> "등록 완료"; else -> "이력서 등록" },
            onBack = goBack,
            step = if (step < 2) 0 else step,
            footer = {
                AppButton(
                    when (step) { 3 -> "면접 준비하기"; 2 -> "이력서 등록하기"; else -> "내용 확인하기" },
                    {
                        when (step) {
                            3 -> onStart()
                            2 -> { onRegister(name.trim(), role.trim(), summary); step = 3 }
                            else -> step = 2
                        }
                    },
                    enabled = step == 3 || step > 0 && name.isNotBlank() && role.isNotBlank(),
                )
            },
        ) {
            if (step == 3) {
                AppInfoBanner("이 이력서를 선택해 모의면접을 준비할 수 있어요.", title = "이력서를 등록했어요", tone = AppTone.Success)
                Text(name, style = AppTheme.typography.title, color = AppTheme.colors.textPrimary)
                Text("$role · $career", style = AppTheme.typography.body, color = AppTheme.colors.textSecondary)
            } else {
                Text(if (step == 2) "2/3 · 내용을 확인하고 필요하면 수정하세요." else "1/3 · 샘플 PDF 선택",
                    style = AppTheme.typography.bodyStrong, color = AppTheme.colors.textPrimary)
                if (step < 2) {
                    if (step == 1) Text("김건우_안드로이드_이력서.pdf · 2페이지", style = AppTheme.typography.body)
                    AppButton(if (step == 0) "샘플 PDF 선택" else "파일 변경", {
                        step = if (step == 0) 1 else 0
                        if (name.isBlank()) name = "안드로이드 개발 지원용"
                        if (role.isBlank()) role = "안드로이드 개발"
                    }, variant = AppButtonVariant.Secondary)
                }
                if (step > 0) {
                    AppTextField(name, { name = it }, label = "이력서 이름")
                    AppTextField(role, { role = it }, label = "지원 직무")
                    if (step == 2) {
                        AppTextField(summary, { summary = it }, label = "프로젝트 경험", singleLine = false, minLines = 4)
                        AppButton("원본 PDF 확대 보기", { preview = true }, variant = AppButtonVariant.Secondary)
                    } else {
                        Text("지원 경력", style = AppTheme.typography.label)
                        AppSegmentedTabs(listOf(AppTabOption("신입·인턴", "신입·인턴"), AppTabOption("경력", "경력")), career, { career = it })
                    }
                } else {
                    Text("시연용 PDF로 등록 흐름을 체험할 수 있어요.", style = AppTheme.typography.bodySmall)
                }
            }
        }
        return
    }
    BackHandler(step == 2) { step = 1 }
    AppNavigationShell(AppNavDestination.Resume, onNavigate, sidebarFooter = { StandardSidebarFooter(userName) }) {
        AppPage(scrollKey = if (step < 2) 0 else step) {
            AppPageHeader(
                title = when(step) { 2 -> "AI가 읽은 내용을 확인해주세요"; 3 -> "이력서 등록이 완료됐어요"; else -> "나를 소개할 이력서를 등록해보세요" },
                eyebrow = "MY RESUMES",
                subtitle = if (step == 2) "빠진 경험이나 잘못 읽힌 내용을 수정하면, 더 정확한 질문을 받을 수 있어요." else "지원할 때 제출한 이력서로, 내 경험에 맞는 면접 질문을 준비해요.",
                trailing = { AppBadge(if(step == 3) "등록 완료" else "이력서 등록") })
            if (showSteps && step < 3) Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                listOf("PDF 업로드", "추출 내용 확인", "등록 완료").forEachIndexed { i, label ->
                    AppBadge("${if(i == 0 && step == 2) "✓" else (i+1).toString()}  $label",
                        tone = if (i == if(step == 2) 1 else 0) AppTone.Primary else AppTone.Neutral)
                }
            }
            val left: @Composable () -> Unit = {
                AppCard(spacing = 18.dp) {
                    AppCardHeader(if(step == 2) "원본 이력서" else "이력서 PDF", trailing = {
                        if(step == 2) AppButton("파일 변경", { step = 0 }, variant = AppButtonVariant.Text, fullWidth = false)
                    })
                    if(step == 2) {
                        Text("김건우_안드로이드_이력서.pdf · PDF · 2페이지", style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
                        AppIllustration(R.drawable.figma_pdf_preview, Modifier.fillMaxWidth().height(320.dp))
                        Text("✓ 텍스트 추출 완료", style = AppTheme.typography.caption, color = AppTheme.colors.success)
                    } else {
                        Text(if(step == 3) "이력서가 안전하게 등록됐어요." else "텍스트를 선택할 수 있는 PDF를 준비해주세요.", style = AppTheme.typography.bodySmall, color = AppTheme.colors.textSecondary)
                        AppFileDropzone(
                            if(step == 0) "면접의 시작, 내 이력서 한 장" else "이력서 업로드 완료",
                            state = if(step == 0) AppDropzoneState.Empty else AppDropzoneState.Uploaded,
                            description = if(step == 0) "기기에 저장된 PDF 파일을 선택해주세요." else "김건우_안드로이드_이력서.pdf",
                            actionLabel = if(step == 0) "PDF 파일 선택하기" else "파일 변경",
                            onAction = { step = 1; if(name.isBlank()) name = "안드로이드 개발 지원용"; if(role.isBlank()) role = "안드로이드 개발" },
                            meta = if(step == 0) "PDF 형식 · 텍스트가 포함된 문서" else "PDF · 2페이지")
                        Text("업로드 전에 확인해주세요", style = AppTheme.typography.bodyStrong, color = AppTheme.colors.textPrimary)
                        Text("스캔·이미지 PDF는 내용을 읽기 어려울 수 있어요.\n이 시연에서는 실제 파일 대신 샘플 PDF를 사용해요.", style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
                    }
                }
            }
            val right: @Composable () -> Unit = {
                AppCard(spacing = 18.dp) {
                    AppCardHeader(if(step == 2) "이력서 핵심 요약" else if(step == 3) "등록한 면접 정보" else "어떤 면접을 준비하시나요?")
                    AppTextField(name, { name = it }, label = "이력서 이름", placeholder = "이력서 이름을 입력해주세요", readOnly = step == 3)
                    AppTextField(role, { role = it }, label = "지원 직무", placeholder = "지원 직무를 입력해주세요", readOnly = step == 3)
                    if(step == 2) {
                        AppInfoBanner("원본과 비교하고, 빠진 경험이나 잘못 읽힌 내용을 수정해주세요.", tone = AppTone.Primary, icon = AppIcons.Check)
                        AppTextField(summary, { summary = it }, label = "프로젝트 경험", singleLine = false, minLines = 7)
                    } else {
                        Text("지원 경력", style = AppTheme.typography.label, color = AppTheme.colors.textPrimary)
                        AppSegmentedTabs(listOf(AppTabOption("신입·인턴", "신입·인턴"), AppTabOption("경력", "경력")),
                            career, { if(step != 3) career = it })
                        AppInfoBanner("주소·연락처 등 면접에 필요 없는 정보는 가린 뒤 업로드해도 괜찮아요.", title = "필요한 경험만 담아도 충분해요")
                    }
                }
            }
            if(AppTheme.formFactor == AppFormFactor.Tablet) Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Box(Modifier.weight(if(step == 2) .65f else 1.75f)) { left() }
                Box(Modifier.weight(if(step == 2) 1.5f else 1f)) { right() }
            } else { left(); right() }
            AppInfoBanner(if(step == 3) "이력서 등록이 완료됐어요. 이제 면접을 시작할 수 있어요." else "수정한 내용으로 맞춤 면접을 준비해요.",
                title = "이력서는 내 이력서에서 언제든 수정하거나 삭제할 수 있어요.")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AppButton(if(step == 2) "이전" else "취소", { if(step == 2) step = 1 else onBack() },
                    Modifier.weight(1f), variant = AppButtonVariant.Secondary)
                AppButton(when { step == 3 -> "면접 시작하기"; step == 2 || !showSteps -> "이력서 등록하기"; else -> "내용 확인하기" }, {
                    when {
                        step == 3 -> onStart()
                        step == 2 || !showSteps -> { onRegister(name, role, summary); step = 3 }
                        else -> step = 2
                    }
                }, Modifier.weight(2f), enabled = step > 0 && name.isNotBlank() && role.isNotBlank())
            }
        }
    }
}
