package moe.misakachan.chapssalddeok.presentation.resume

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import moe.misakachan.chapssalddeok.ui.component.layout.PhoneNavigationShell
import moe.misakachan.chapssalddeok.ui.preview.PreviewPhone
import moe.misakachan.chapssalddeok.ui.preview.PhonePreviewFrame
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

/**
 * 폰 이력서: PDF 올리기 칸, 등록된 이력서 목록, 안내를 한 줄로 쌓는다.
 * 폰용 시안이 아직 없어서 태블릿 시안을 1열로 재배치한 임시 구성이다.
 */
@Composable
fun ResumePhoneScreen(state: ResumeUiState, actions: ResumeActions) {
    PhoneNavigationShell(selected = AppNavDestination.Resume, onSelect = actions.onNavigate) {
        AppPage {
            AppPageHeader(title = "내 이력서", subtitle = "등록 ${state.resumes.size}/${ResumeUiState.MAX_RESUMES}")
            state.error?.let {
                AppInfoBanner(it, tone = AppTone.Error)
                AppButton("다시 불러오기", actions.onRetry, variant = AppButtonVariant.Text, size = AppButtonSize.Small, fullWidth = false)
            }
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
            AppButton(if (state.uploading) "등록 중…" else "이력서 추가", actions.onUpload, enabled = state.canUpload, loading = state.uploading)
            AppInfoBanner(
                "주소·연락처 등 면접에 필요 없는 정보는 가린 뒤 업로드해도 괜찮아요.",
                title = "필요한 경험만 담아도 충분해요", tone = AppTone.Neutral,
            )
        }
    }
}

@PreviewPhone
@Composable
private fun ResumePhonePreview() {
    ChapssalddeokTheme(AppFormFactor.Phone) { PhonePreviewFrame { ResumePhoneScreen(sampleResumeState, ResumeActions()) } }
}

@PreviewPhone
@Composable
private fun ResumePhoneEmptyPreview() {
    ChapssalddeokTheme(AppFormFactor.Phone) { PhonePreviewFrame { ResumePhoneScreen(emptyResumeState, ResumeActions()) } }
}
