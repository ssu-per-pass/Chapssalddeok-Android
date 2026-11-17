package moe.misakachan.chapssalddeok.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import moe.misakachan.chapssalddeok.R

/**
 * 디자인의 색상 토큰. 값은 res/values/colors.xml에 있고, 컴포넌트는 여기서만 색을 읽는다.
 * Material 색상 체계(MaterialTheme.colorScheme)에는 [toColorScheme]로 대응시켜 둔다.
 */
@Immutable
data class AppColors(
    val primary: Color,
    val primaryPressed: Color,
    val primarySoft: Color,
    val primaryTint: Color,
    val primaryBorder: Color,
    val primaryLight: Color,
    val primaryMuted: Color,
    val background: Color,
    val surface: Color,
    val surfaceSoft: Color,
    val surfaceMuted: Color,
    val border: Color,
    val borderStrong: Color,
    val borderFocus: Color,
    val divider: Color,
    val textPrimary: Color,
    val textBody: Color,
    val textSecondary: Color,
    val textHint: Color,
    val textOnPrimary: Color,
    val success: Color,
    val successSoft: Color,
    val warning: Color,
    val warningSoft: Color,
    val error: Color,
    val errorSoft: Color,
    val info: Color,
    val infoSoft: Color,
    val cameraBackground: Color,
    val cameraFigure: Color,
)

@Composable
fun appColors(): AppColors = AppColors(
    primary = colorResource(R.color.primary),
    primaryPressed = colorResource(R.color.primary_pressed),
    primarySoft = colorResource(R.color.primary_soft),
    primaryTint = colorResource(R.color.primary_tint),
    primaryBorder = colorResource(R.color.primary_border),
    primaryLight = colorResource(R.color.primary_light),
    primaryMuted = colorResource(R.color.primary_muted),
    background = colorResource(R.color.background),
    surface = colorResource(R.color.surface),
    surfaceSoft = colorResource(R.color.surface_soft),
    surfaceMuted = colorResource(R.color.surface_muted),
    border = colorResource(R.color.border),
    borderStrong = colorResource(R.color.border_strong),
    borderFocus = colorResource(R.color.border_focus),
    divider = colorResource(R.color.divider),
    textPrimary = colorResource(R.color.text_primary),
    textBody = colorResource(R.color.text_body),
    textSecondary = colorResource(R.color.text_secondary),
    textHint = colorResource(R.color.text_hint),
    textOnPrimary = colorResource(R.color.text_on_primary),
    success = colorResource(R.color.success),
    successSoft = colorResource(R.color.success_soft),
    warning = colorResource(R.color.warning),
    warningSoft = colorResource(R.color.warning_soft),
    error = colorResource(R.color.error),
    errorSoft = colorResource(R.color.error_soft),
    info = colorResource(R.color.info),
    infoSoft = colorResource(R.color.info_soft),
    cameraBackground = colorResource(R.color.camera_background),
    cameraFigure = colorResource(R.color.camera_figure),
)

val LocalAppColors = staticCompositionLocalOf<AppColors> { error("ChapssalddeokTheme 안에서만 쓸 수 있습니다") }
