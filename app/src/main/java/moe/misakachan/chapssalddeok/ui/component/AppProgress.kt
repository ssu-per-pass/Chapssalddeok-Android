package moe.misakachan.chapssalddeok.ui.component

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

/**
 * 단계 표시(PDF 업로드 › 추출 내용 확인 › 등록 완료).
 * 태블릿은 모든 단계 이름을 가로로 보이고, 폰은 지금 단계 이름만 보이고 나머지는 번호만 보인다.
 *
 * @param current 지금 단계(0부터)
 */
@Composable
fun AppStepIndicator(steps: List<String>, current: Int, modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    val showAllLabels = AppTheme.formFactor == AppFormFactor.Tablet
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        steps.forEachIndexed { index, label ->
            val done = index < current
            val active = index == current
            Box(
                Modifier.size(28.dp).background(if (done || active) colors.primary else colors.divider, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (done) {
                    AppIcon(AppIcons.Check, tint = colors.textOnPrimary, size = 16.dp)
                } else {
                    Text("${index + 1}", style = AppTheme.typography.caption, color = if (active) colors.textOnPrimary else colors.textSecondary)
                }
            }
            if (showAllLabels || active) {
                Text(
                    label,
                    style = if (active) AppTheme.typography.bodyStrong else AppTheme.typography.body,
                    color = if (active) colors.textPrimary else colors.textSecondary,
                )
            }
            if (index < steps.lastIndex) {
                AppIcon(AppIcons.ChevronRight, tint = colors.textSecondary, size = 18.dp)
            }
        }
    }
}

/**
 * 마이크 입력 세기 막대(0.0~1.0). 켜진 만큼 주황빛 막대로 채운다.
 *
 * @param bars 막대 개수(기본은 태블릿 32개, 폰 20개)
 */
@Composable
fun AppLevelMeter(
    level: Float,
    modifier: Modifier = Modifier,
    bars: Int = if (AppTheme.formFactor == AppFormFactor.Tablet) 32 else 20,
) {
    val colors = AppTheme.colors
    val lit = (level.coerceIn(0f, 1f) * bars).toInt()
    Row(
        modifier
            .fillMaxWidth()
            .background(colors.surfaceSoft, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(bars) { index ->
            Box(Modifier.size(width = 6.dp, height = 16.dp).background(if (index < lit) colors.primaryMuted else colors.divider, RoundedCornerShape(2.dp)))
        }
    }
}

/**
 * 음성 파형 장식(AI 면접관이 말하는 중 등).
 *
 * @param active true면 일부 막대가 숨 쉬듯 깜빡인다
 */
@Composable
fun AppWaveform(modifier: Modifier = Modifier, active: Boolean = true) {
    val colors = AppTheme.colors
    val heights = listOf(6, 12, 20, 10, 28, 14, 22, 8, 16, 6)
    val transition = rememberInfiniteTransition(label = "waveform")
    val phase by transition.animateFloat(0.45f, 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "waveformAlpha")
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        heights.forEachIndexed { index, h ->
            Box(
                Modifier
                    .size(width = 4.dp, height = h.dp)
                    .alpha(if (active && index % 2 == 0) phase else 1f)
                    .background(if (index % 3 == 0) colors.primary else colors.primaryMuted, RoundedCornerShape(2.dp)),
            )
        }
    }
}

/** 점 열 진행 표시(다음 질문 준비 중 등). [activeIndex]가 켜진 점. */
@Composable
fun AppProgressDots(count: Int, activeIndex: Int, modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(count) { index ->
            Box(Modifier.size(5.dp).background(if (index == activeIndex) colors.primary else colors.divider, CircleShape))
        }
    }
}

/** 로딩 중 자리표시 막대(스켈레톤). 크기는 [modifier]로 정한다. */
@Composable
fun AppSkeleton(modifier: Modifier = Modifier, shape: RoundedCornerShape = RoundedCornerShape(10.dp)) {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val alpha by transition.animateFloat(0.45f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "skeletonAlpha")
    Box(modifier.alpha(alpha).background(AppTheme.colors.surfaceMuted, shape))
}

/** 글줄 모양 스켈레톤 여러 줄. */
@Composable
fun AppSkeletonLines(lines: Int, modifier: Modifier = Modifier, lineHeight: Dp = 14.dp) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        repeat(lines) { index ->
            AppSkeleton(Modifier.fillMaxWidth(if (index == lines - 1) 0.6f else 1f).height(lineHeight))
        }
    }
}

/** 동그란 진행 표시. */
@Composable
fun AppLoadingIndicator(modifier: Modifier = Modifier, size: Dp = 28.dp) {
    CircularProgressIndicator(modifier.width(size).height(size), color = AppTheme.colors.primary, strokeWidth = 3.dp)
}
