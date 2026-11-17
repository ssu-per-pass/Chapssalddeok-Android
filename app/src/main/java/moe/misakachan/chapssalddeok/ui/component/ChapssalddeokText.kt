package moe.misakachan.chapssalddeok.ui.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Shared UI boundary; replace its styling when the design system is ready. */
@Composable
fun ChapssalddeokText(text: String, modifier: Modifier = Modifier) {
    Text(text = text, modifier = modifier)
}
