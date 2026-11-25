package moe.misakachan.chapssalddeok.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 화면 종류. 디자인은 태블릿을 기준으로 만들었고, 폰은 같은 컴포넌트를 폰 크기로 따로 맞춘다.
 * 폴더블은 펼쳤을 때(너비 600dp 이상) [Tablet]으로, 접었을 때는 [Phone]으로 본다.
 */
enum class AppFormFactor {
    Phone,
    Tablet,
    ;

    companion object {
        const val TABLET_MIN_WIDTH_DP = 600

        fun fromWidthDp(widthDp: Int): AppFormFactor = if (widthDp >= TABLET_MIN_WIDTH_DP) Tablet else Phone
    }
}

@Composable
fun currentFormFactor(): AppFormFactor = AppFormFactor.fromWidthDp(LocalConfiguration.current.screenWidthDp)

/** 화면 종류별 간격과 크기. 컴포넌트는 숫자를 직접 쓰지 않고 이 값을 쓴다. */
@Immutable
data class AppDimens(
    val pagePadding: Dp,
    val sectionGap: Dp,
    val cardPadding: Dp,
    val cardRadius: Dp,
    val controlRadius: Dp,
    val chipRadius: Dp,
    val buttonHeight: Dp,
    val buttonHeightSmall: Dp,
    val fieldHeight: Dp,
    val iconSize: Dp,
    val navBarHeight: Dp,
    val sidebarWidth: Dp,
    val contentMaxWidth: Dp,
) {
    companion object {
        val Tablet = AppDimens(
            pagePadding = 40.dp,
            sectionGap = 24.dp,
            cardPadding = 24.dp,
            cardRadius = 20.dp,
            controlRadius = 12.dp,
            chipRadius = 8.dp,
            buttonHeight = 48.dp,
            buttonHeightSmall = 40.dp,
            fieldHeight = 48.dp,
            iconSize = 24.dp,
            navBarHeight = 72.dp,
            sidebarWidth = 208.dp,
            contentMaxWidth = 1152.dp,
        )

        val Phone = AppDimens(
            pagePadding = 20.dp,
            sectionGap = 16.dp,
            cardPadding = 20.dp,
            cardRadius = 20.dp,
            controlRadius = 12.dp,
            chipRadius = 8.dp,
            buttonHeight = 52.dp,
            buttonHeightSmall = 40.dp,
            fieldHeight = 52.dp,
            iconSize = 24.dp,
            navBarHeight = 72.dp,
            sidebarWidth = 208.dp,
            contentMaxWidth = Dp.Unspecified,
        )

        fun of(formFactor: AppFormFactor): AppDimens = if (formFactor == AppFormFactor.Phone) Phone else Tablet
    }
}

val LocalAppFormFactor = staticCompositionLocalOf { AppFormFactor.Tablet }
val LocalAppDimens = staticCompositionLocalOf { AppDimens.Tablet }
