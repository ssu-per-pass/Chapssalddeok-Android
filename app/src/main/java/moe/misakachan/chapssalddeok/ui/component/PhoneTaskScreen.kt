package moe.misakachan.chapssalddeok.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

/** Keeps workflow actions visible while allowing the form to scroll above the keyboard. */
@Composable
internal fun PhoneTaskScreen(
    title: String,
    onBack: () -> Unit,
    step: Int,
    footer: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(Modifier.fillMaxSize().background(AppTheme.colors.background).safeDrawingPadding().imePadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            AppButton("이전", onBack, variant = AppButtonVariant.Text, fullWidth = false)
            Text(title, Modifier.weight(1f), style = AppTheme.typography.title, color = AppTheme.colors.textPrimary)
        }
        AppPage(Modifier.weight(1f), scrollKey = step, content = content)
        HorizontalDivider(color = AppTheme.colors.border)
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), content = footer)
    }
}
