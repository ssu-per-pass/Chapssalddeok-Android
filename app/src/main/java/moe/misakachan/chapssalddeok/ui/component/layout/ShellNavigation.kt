package moe.misakachan.chapssalddeok.ui.component.layout

import androidx.compose.runtime.staticCompositionLocalOf

/** 폰/태블릿 셸 공통 진입점. AppNavHost가 실제 이동 동작을 제공한다. */
val LocalOpenSettings = staticCompositionLocalOf<() -> Unit> { {} }
val LocalOpenSchedule = staticCompositionLocalOf<() -> Unit> { {} }
val LocalOpenProfile = staticCompositionLocalOf<() -> Unit> { {} }
val LocalProfileStatus = staticCompositionLocalOf { "취업 준비 중" }
