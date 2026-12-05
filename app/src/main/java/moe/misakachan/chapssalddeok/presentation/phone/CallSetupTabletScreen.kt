package moe.misakachan.chapssalddeok.presentation.phone

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.component.AppButton
import moe.misakachan.chapssalddeok.ui.component.AppLogo
import moe.misakachan.chapssalddeok.ui.component.AppMascot
import moe.misakachan.chapssalddeok.ui.component.AppPage
import moe.misakachan.chapssalddeok.ui.component.AppPageHeader
import moe.misakachan.chapssalddeok.ui.component.MascotFace
import moe.misakachan.chapssalddeok.ui.preview.PreviewTablet
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

/** 태블릿·폴더블 전화면접 준비: 왼쪽 안내와 마스코트, 오른쪽에 켜야 할 설정 목록. */
@Composable
fun CallSetupTabletScreen(state: CallSetupUiState, actions: CallSetupActions) {
    val colors = AppTheme.colors
    AppPage(Modifier.safeDrawingPadding()) {
        AppLogo()
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(48.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(
                Modifier.weight(1f).background(colors.primarySoft, RoundedCornerShape(32.dp)).padding(48.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                AppMascot(MascotFace.Smile, width = 200.dp)
                AppPageHeader(CALL_SETUP_TITLE, subtitle = CALL_SETUP_SUBTITLE)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                state.items.forEach { CallSetupRow(it, onEnable = { actions.onEnable(it.requirement) }) }
                AppButton(
                    if (state.ready) "완료" else "필수 설정을 켜면 완료할 수 있어요",
                    actions.onDone, Modifier.padding(top = 8.dp), enabled = state.ready,
                )
            }
        }
    }
}

@PreviewTablet
@Composable
private fun CallSetupTabletPreview() {
    ChapssalddeokTheme(AppFormFactor.Tablet) { CallSetupTabletScreen(sampleCallSetupState, CallSetupActions()) }
}

@PreviewTablet
@Composable
private fun CallSetupTabletReadyPreview() {
    ChapssalddeokTheme(AppFormFactor.Tablet) { CallSetupTabletScreen(readyCallSetupState, CallSetupActions()) }
}
