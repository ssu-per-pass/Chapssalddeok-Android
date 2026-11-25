package moe.misakachan.chapssalddeok.ui.component.layout

import androidx.compose.runtime.staticCompositionLocalOf

/** Shared settings entry for the existing phone and tablet shells. */
val LocalSampleSettings = staticCompositionLocalOf<() -> Unit> { {} }
val LocalSampleSchedule = staticCompositionLocalOf<() -> Unit> { {} }
val LocalSampleProfile = staticCompositionLocalOf<() -> Unit> { {} }
val LocalProfileStatus = staticCompositionLocalOf { "취업 준비 중" }
