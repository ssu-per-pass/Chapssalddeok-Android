package moe.misakachan.chapssalddeok.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

/** 배지·알림·피드백 카드가 같이 쓰는 색 조합. */
enum class AppTone {
    Primary,
    Success,
    Warning,
    Error,
    Info,
    Neutral,
}

/** [AppTone]의 배경색. */
@Composable
fun AppTone.container(): Color = with(AppTheme.colors) {
    when (this@container) {
        AppTone.Primary -> primarySoft
        AppTone.Success -> successSoft
        AppTone.Warning -> warningSoft
        AppTone.Error -> errorSoft
        AppTone.Info -> infoSoft
        AppTone.Neutral -> surfaceSoft
    }
}

/** [AppTone]의 글자·아이콘 색. */
@Composable
fun AppTone.content(): Color = with(AppTheme.colors) {
    when (this@content) {
        AppTone.Primary -> primary
        AppTone.Success -> success
        AppTone.Warning -> warning
        AppTone.Error -> error
        AppTone.Info -> info
        AppTone.Neutral -> textSecondary
    }
}
