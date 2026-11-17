package moe.misakachan.chapssalddeok.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import moe.misakachan.chapssalddeok.R

/** 본문 글꼴 Pretendard(res/font). 로고 '찹쌀떡' 워드마크는 글꼴이 아니라 이미지(drawable/logo_wordmark)다. */
val Pretendard = FontFamily(
    Font(R.font.pretendard_regular, FontWeight.Normal),
    Font(R.font.pretendard_medium, FontWeight.Medium),
    Font(R.font.pretendard_semibold, FontWeight.SemiBold),
    Font(R.font.pretendard_bold, FontWeight.Bold),
    Font(R.font.pretendard_extrabold, FontWeight.ExtraBold),
)

/** 디자인의 글자 크기 체계. 화면 종류별로 큰 제목만 다르다. */
@Immutable
data class AppTypography(
    val headline: TextStyle,
    val title: TextStyle,
    val subtitle: TextStyle,
    val body: TextStyle,
    val bodyStrong: TextStyle,
    val bodySmall: TextStyle,
    val label: TextStyle,
    val caption: TextStyle,
    val eyebrow: TextStyle,
    val button: TextStyle,
    val buttonSmall: TextStyle,
    val metricValue: TextStyle,
    val metricUnit: TextStyle,
    val question: TextStyle,
    val timer: TextStyle,
) {
    companion object {
        private fun style(size: Int, weight: FontWeight, line: Int, tracking: Double = 0.0) = TextStyle(
            fontFamily = Pretendard,
            fontWeight = weight,
            fontSize = size.sp,
            lineHeight = line.sp,
            letterSpacing = tracking.sp,
        )

        fun of(formFactor: AppFormFactor): AppTypography {
            val tablet = formFactor == AppFormFactor.Tablet
            return AppTypography(
                headline = if (tablet) style(28, FontWeight.Bold, 38, -0.5) else style(24, FontWeight.Bold, 32, -0.4),
                title = style(20, FontWeight.SemiBold, 28, -0.3),
                subtitle = style(18, FontWeight.SemiBold, 26, -0.2),
                body = style(14, FontWeight.Normal, 22),
                bodyStrong = style(14, FontWeight.SemiBold, 22),
                bodySmall = style(13, FontWeight.Normal, 20),
                label = style(14, FontWeight.Medium, 20),
                caption = style(12, FontWeight.Normal, 18),
                eyebrow = style(12, FontWeight.Bold, 16, 0.3),
                button = style(16, FontWeight.SemiBold, 22),
                buttonSmall = style(14, FontWeight.SemiBold, 20),
                metricValue = if (tablet) style(32, FontWeight.Bold, 40, -0.5) else style(28, FontWeight.Bold, 36, -0.4),
                metricUnit = style(13, FontWeight.Medium, 18),
                question = if (tablet) style(28, FontWeight.Bold, 42, -0.5) else style(22, FontWeight.Bold, 32, -0.4),
                timer = style(20, FontWeight.Medium, 26),
            )
        }
    }

    /** Material 위젯(Scaffold 등)이 기본으로 쓰는 글자 모양도 같은 글꼴로 맞춘다. */
    fun toMaterial(): Typography = Typography(
        displayLarge = headline, displayMedium = headline, displaySmall = headline,
        headlineLarge = headline, headlineMedium = headline, headlineSmall = title,
        titleLarge = title, titleMedium = subtitle, titleSmall = bodyStrong,
        bodyLarge = body, bodyMedium = body, bodySmall = bodySmall,
        labelLarge = button, labelMedium = label, labelSmall = caption,
    )
}

val LocalAppTypography = staticCompositionLocalOf { AppTypography.of(AppFormFactor.Tablet) }
