package moe.misakachan.chapssalddeok.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

/** 점선 테두리. */
fun Modifier.dashedBorder(color: Color, radius: Dp, width: Dp = 1.dp, dash: Dp = 6.dp, gap: Dp = 5.dp): Modifier =
    drawBehind {
        val stroke = Stroke(width.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash.toPx(), gap.toPx())))
        val inset = width.toPx() / 2
        drawRoundRect(
            color,
            topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
            size = Size(size.width - inset * 2, size.height - inset * 2),
            cornerRadius = CornerRadius(radius.toPx()),
            style = stroke,
        )
    }

/** 파일 올리기 칸의 상태. */
enum class AppDropzoneState { Empty, Uploaded, Error }

/**
 * 이력서 PDF 올리기 칸(점선 테두리).
 *
 * @param state Empty=아직 없음, Uploaded=올림, Error=오류
 * @param title 칸 제목(예: '이력서 PDF를 올려주세요' / '이력서 업로드 완료')
 * @param description 제목 아래 설명 또는 파일 이름
 * @param actionLabel 주 버튼 글자(예: '파일 선택' / '파일 변경'). null이면 버튼이 없다
 * @param meta 버튼 아래 작은 글자(예: 'PDF · 2페이지')
 */
@Composable
fun AppFileDropzone(
    title: String,
    modifier: Modifier = Modifier,
    state: AppDropzoneState = AppDropzoneState.Empty,
    description: String? = null,
    actionLabel: String? = null,
    onAction: () -> Unit = {},
    meta: String? = null,
) {
    val colors = AppTheme.colors
    val shape = RoundedCornerShape(AppTheme.dimens.cardRadius - 8.dp)
    val borderColor = if (state == AppDropzoneState.Error) colors.error else colors.primaryBorder
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (state == AppDropzoneState.Error) colors.errorSoft else colors.primaryTint, shape)
            .dashedBorder(borderColor, AppTheme.dimens.cardRadius - 8.dp)
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(Modifier.size(64.dp).background(colors.primarySoft, RoundedCornerShape(20.dp)), contentAlignment = Alignment.Center) {
            AppIcon(AppIcons.Document, tint = colors.primary, size = 28.dp)
        }
        Text(title, style = AppTheme.typography.subtitle, color = colors.textPrimary, textAlign = TextAlign.Center)
        if (description != null) {
            Text(description, style = AppTheme.typography.bodySmall, color = if (state == AppDropzoneState.Error) colors.error else colors.textSecondary, textAlign = TextAlign.Center)
        }
        if (actionLabel != null) {
            AppButton(actionLabel, onAction, Modifier.padding(top = 6.dp), fullWidth = false)
        }
        if (meta != null) Text(meta, style = AppTheme.typography.caption, color = colors.textSecondary)
    }
}

/** 질문별 피드백 목록의 한 줄(번호, 제목, 상태 배지). [selected]면 제목이 주황색이다. */
@Composable
fun AppQuestionRow(
    number: Int,
    title: String,
    badgeText: String,
    modifier: Modifier = Modifier,
    badgeTone: AppTone = AppTone.Success,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val colors = AppTheme.colors
    androidx.compose.foundation.layout.Row(
        modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("%02d".format(number), style = AppTheme.typography.caption, color = colors.textSecondary)
        Text(
            title,
            Modifier.weight(1f),
            style = if (selected) AppTheme.typography.bodyStrong else AppTheme.typography.body,
            color = if (selected) colors.primary else colors.textPrimary,
        )
        AppBadge(badgeText, tone = badgeTone, shape = AppBadgeShape.Pill)
    }
}
