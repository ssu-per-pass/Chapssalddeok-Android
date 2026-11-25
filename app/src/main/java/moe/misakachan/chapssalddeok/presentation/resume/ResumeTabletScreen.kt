package moe.misakachan.chapssalddeok.presentation.resume

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.component.AppBadge
import moe.misakachan.chapssalddeok.ui.component.AppButton
import moe.misakachan.chapssalddeok.ui.component.AppButtonSize
import moe.misakachan.chapssalddeok.ui.component.AppButtonVariant
import moe.misakachan.chapssalddeok.ui.component.AppCard
import moe.misakachan.chapssalddeok.ui.component.AppCardHeader
import moe.misakachan.chapssalddeok.ui.component.AppDropzoneState
import moe.misakachan.chapssalddeok.ui.component.AppFileDropzone
import moe.misakachan.chapssalddeok.ui.component.AppIcon
import moe.misakachan.chapssalddeok.ui.component.AppIcons
import moe.misakachan.chapssalddeok.ui.component.AppInfoBanner
import moe.misakachan.chapssalddeok.ui.component.AppLoadingIndicator
import moe.misakachan.chapssalddeok.ui.component.AppPage
import moe.misakachan.chapssalddeok.ui.component.AppPageHeader
import moe.misakachan.chapssalddeok.ui.component.AppTone
import moe.misakachan.chapssalddeok.ui.component.EmptyState
import moe.misakachan.chapssalddeok.ui.component.layout.AppNavDestination
import moe.misakachan.chapssalddeok.ui.component.layout.StandardSidebarFooter
import moe.misakachan.chapssalddeok.ui.component.layout.TabletNavigationShell
import moe.misakachan.chapssalddeok.ui.preview.PreviewTablet
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

/** 태블릿·폴더블 이력서: 왼쪽 PDF 올리기, 오른쪽 등록된 이력서 목록. 디자인 `A-R01`을 서버 기능에 맞게 옮겼다. */
@Composable
fun ResumeTabletScreen(state: ResumeUiState, actions: ResumeActions) {
    TabletNavigationShell(
        selected = AppNavDestination.Resume,
        onSelect = actions.onNavigate,
        sidebarFooter = { StandardSidebarFooter(state.userName) },
    ) {
        AppPage {
            AppPageHeader(
                title = "나를 소개할 이력서를 등록해보세요",
                eyebrow = "MY RESUME",
                subtitle = "지원할 때 제출한 이력서로, 내 경험에 맞는 면접 질문을 준비해요.",
                trailing = { AppBadge("이력서 ${state.resumes.size}/${ResumeUiState.MAX_RESUMES}") },
            )
            state.error?.let {
                AppInfoBanner(it, tone = AppTone.Error)
                AppButton("다시 불러오기", actions.onRetry, variant = AppButtonVariant.Text, size = AppButtonSize.Small, fullWidth = false)
            }
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                AppCard(Modifier.weight(1.7f).fillMaxHeight(), spacing = 16.dp) {
                    AppCardHeader("이력서 PDF")
                    Text("업로드한 이력서를 확인해주세요. PDF 5MB·20쪽까지 올릴 수 있어요.", style = AppTheme.typography.bodySmall, color = AppTheme.colors.textSecondary)
                    val latest = state.resumes.firstOrNull()
                    when {
                        latest == null -> AppFileDropzone(
                            "이력서 PDF를 올려주세요", description = "스캔한 이미지 PDF는 읽을 수 없어요.",
                            actionLabel = "파일 선택", onAction = actions.onUpload, meta = "PDF · 5MB 이하",
                        )
                        else -> AppFileDropzone(
                            "이력서 업로드 완료", state = AppDropzoneState.Uploaded, description = latest.fileName,
                            actionLabel = "파일 추가", onAction = actions.onUpload, meta = latest.subtitle,
                        )
                    }
                    AppButton(
                        if (state.uploading) "올리는 중…" else "PDF 이력서 올리기",
                        actions.onUpload, enabled = state.canUpload, loading = state.uploading,
                    )
                }
                Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(24.dp)) {
                    AppCard(spacing = 12.dp) {
                        AppCardHeader("등록된 이력서")
                        if (state.loading && state.resumes.isEmpty()) {
                            AppLoadingIndicator()
                        } else if (state.resumes.isEmpty()) {
                            EmptyState("아직 올린 이력서가 없어요.")
                        } else {
                            state.resumes.forEach { item ->
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Box(Modifier.size(40.dp).background(AppTheme.colors.primarySoft, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                                        AppIcon(AppIcons.Document, tint = AppTheme.colors.primary, size = 20.dp)
                                    }
                                    Column(Modifier.weight(1f)) {
                                        Text(item.fileName, style = AppTheme.typography.bodyStrong, color = AppTheme.colors.textPrimary)
                                        Text(item.subtitle, style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
                                    }
                                    AppButton("삭제", { actions.onDelete(item) }, enabled = state.deletingId == null, variant = AppButtonVariant.Text, size = AppButtonSize.Small, fullWidth = false)
                                }
                            }
                        }
                    }
                    AppInfoBanner(
                        "주소·연락처 등 면접에 필요 없는 정보는 가린 뒤 업로드해도 괜찮아요.",
                        title = "필요한 경험만 담아도 충분해요", tone = AppTone.Neutral,
                    )
                }
            }
        }
    }
}

@PreviewTablet
@Composable
private fun ResumeTabletPreview() {
    ChapssalddeokTheme(AppFormFactor.Tablet) { ResumeTabletScreen(sampleResumeState, ResumeActions()) }
}

@PreviewTablet
@Composable
private fun ResumeTabletEmptyPreview() {
    ChapssalddeokTheme(AppFormFactor.Tablet) { ResumeTabletScreen(emptyResumeState, ResumeActions()) }
}
