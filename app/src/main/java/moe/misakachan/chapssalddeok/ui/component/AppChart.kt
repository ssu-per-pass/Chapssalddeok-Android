package moe.misakachan.chapssalddeok.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

/** 점수 막대 하나. [score]가 null이면(리포트 없음) 빈 자리표시로 보인다. */
@Immutable
data class AppScoreBar(val label: String, val score: Int?, val pass: Boolean? = null)

/**
 * 면접 점수 추이 막대 그래프(0~100점). 찹쌀떡(합격)은 주황, 미역국(불합격)은 붉은 계열로 칠한다.
 *
 * @param chartHeight 막대가 자라는 영역의 높이
 */
@Composable
fun AppScoreBars(bars: List<AppScoreBar>, modifier: Modifier = Modifier, chartHeight: Dp = 120.dp) {
    val colors = AppTheme.colors
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Bottom) {
        bars.forEach { bar ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(bar.score?.toString() ?: "-", style = AppTheme.typography.caption, color = colors.textSecondary)
                Box(Modifier.height(chartHeight).width(28.dp), contentAlignment = Alignment.BottomCenter) {
                    val fraction = ((bar.score ?: 0).coerceIn(0, 100) / 100f).coerceAtLeast(0.04f)
                    Box(
                        Modifier
                            .width(28.dp)
                            .height(chartHeight * fraction)
                            .background(
                                when {
                                    bar.score == null -> colors.divider
                                    bar.pass == false -> colors.error
                                    else -> colors.primary
                                },
                                RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
                            ),
                    )
                }
                Text(bar.label, style = AppTheme.typography.caption, color = colors.textSecondary)
            }
        }
    }
}
