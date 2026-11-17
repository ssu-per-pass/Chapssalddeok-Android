package moe.misakachan.chapssalddeok.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

enum class AppBadgeShape { Rounded, Pill }

/**
 * 작은 상태 표시(준비 완료, 완벽해요, 예약됨 등).
 *
 * @param tone 색 조합
 * @param shape Rounded=모서리가 둥근 사각형(칩), Pill=알약
 */
@Composable
fun AppBadge(
    text: String,
    modifier: Modifier = Modifier,
    tone: AppTone = AppTone.Primary,
    shape: AppBadgeShape = AppBadgeShape.Rounded,
) {
    val radius = if (shape == AppBadgeShape.Pill) 999.dp else AppTheme.dimens.chipRadius
    Text(
        text,
        style = AppTheme.typography.caption,
        color = tone.content(),
        modifier = modifier
            .background(tone.container(), RoundedCornerShape(radius))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}
