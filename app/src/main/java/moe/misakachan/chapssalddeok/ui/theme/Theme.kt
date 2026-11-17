package moe.misakachan.chapssalddeok.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

/** 디자인 색상을 Material 색상 체계에 대응시킨다. 라이트 테마 하나뿐이고 동적 색상은 쓰지 않는다. */
fun AppColors.toColorScheme(): ColorScheme = lightColorScheme(
    primary = primary,
    onPrimary = textOnPrimary,
    primaryContainer = primarySoft,
    onPrimaryContainer = primary,
    secondary = textSecondary,
    onSecondary = textOnPrimary,
    secondaryContainer = surfaceSoft,
    onSecondaryContainer = textPrimary,
    tertiary = success,
    onTertiary = textOnPrimary,
    background = background,
    onBackground = textPrimary,
    surface = surface,
    onSurface = textPrimary,
    surfaceVariant = surfaceSoft,
    onSurfaceVariant = textSecondary,
    surfaceContainerLowest = surface,
    surfaceContainerLow = surface,
    surfaceContainer = surfaceSoft,
    surfaceContainerHigh = surfaceSoft,
    surfaceContainerHighest = surfaceMuted,
    outline = borderStrong,
    outlineVariant = border,
    error = error,
    onError = textOnPrimary,
    errorContainer = errorSoft,
    onErrorContainer = error,
)

/**
 * 앱 테마. [formFactor]를 따로 주지 않으면 화면 너비로 폰/태블릿(폴더블 포함)을 판단한다.
 * 컴포넌트는 [AppTheme]으로 색·글자·간격을 읽는다.
 */
@Composable
fun ChapssalddeokTheme(
    formFactor: AppFormFactor = currentFormFactor(),
    content: @Composable () -> Unit,
) {
    val colors = appColors()
    val typography = AppTypography.of(formFactor)
    CompositionLocalProvider(
        LocalAppColors provides colors,
        LocalAppTypography provides typography,
        LocalAppDimens provides AppDimens.of(formFactor),
        LocalAppFormFactor provides formFactor,
        LocalContentColor provides colors.textPrimary,
    ) {
        MaterialTheme(colorScheme = colors.toColorScheme(), typography = typography.toMaterial(), content = content)
    }
}

object AppTheme {
    val colors: AppColors @Composable @ReadOnlyComposable get() = LocalAppColors.current
    val typography: AppTypography @Composable @ReadOnlyComposable get() = LocalAppTypography.current
    val dimens: AppDimens @Composable @ReadOnlyComposable get() = LocalAppDimens.current
    val formFactor: AppFormFactor @Composable @ReadOnlyComposable get() = LocalAppFormFactor.current
}
