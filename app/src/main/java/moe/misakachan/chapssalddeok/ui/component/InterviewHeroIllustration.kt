package moe.misakachan.chapssalddeok.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

/** Figma's editable microphone card: native shapes, existing mic asset and exact waveform geometry. */
@Composable
fun InterviewHeroIllustration(width: Dp = 236.dp) {
    val scale = width.value / 236f
    Box(Modifier.size(width).background(AppTheme.colors.primaryLight.copy(alpha = .6f), CircleShape), contentAlignment = Alignment.Center) {
        Column(Modifier.rotate(7f).size(142.dp * scale, 160.dp * scale)
            .shadow(16.dp * scale, RoundedCornerShape(26.dp * scale))
            .background(AppTheme.colors.surface, RoundedCornerShape(26.dp * scale)).padding(20.dp * scale),
            verticalArrangement = Arrangement.spacedBy(14.dp * scale)) {
            Box(Modifier.size(56.dp * scale).background(AppTheme.colors.primary, RoundedCornerShape(18.dp * scale)), contentAlignment = Alignment.Center) {
                AppIcon(AppIcons.Mic, tint = AppTheme.colors.textOnPrimary, size = 28.dp * scale)
            }
            Row(Modifier.height(36.dp * scale), horizontalArrangement = Arrangement.spacedBy(5.dp * scale), verticalAlignment = Alignment.CenterVertically) {
                listOf(12, 23, 34, 21, 30, 15, 25, 10).forEachIndexed { index, height ->
                    Box(Modifier.size(6.dp * scale, height.dp * scale).background(if(index < 4) AppTheme.colors.primary else AppTheme.colors.primaryMuted,
                        RoundedCornerShape(3.dp * scale)))
                }
            }
        }
    }
}
