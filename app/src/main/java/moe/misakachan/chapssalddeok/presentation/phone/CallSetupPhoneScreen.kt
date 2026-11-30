package moe.misakachan.chapssalddeok.presentation.phone

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.component.AppButton
import moe.misakachan.chapssalddeok.ui.component.AppMascot
import moe.misakachan.chapssalddeok.ui.component.AppPage
import moe.misakachan.chapssalddeok.ui.component.AppPageHeader
import moe.misakachan.chapssalddeok.ui.component.MascotFace
import moe.misakachan.chapssalddeok.ui.preview.PreviewPhone
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

/**
 * 폰 전화면접 준비: 마스코트, 안내, 켜야 할 설정 목록, 완료 버튼을 세로로 쌓는다.
 * 폰용 시안이 없어서 태블릿 구성을 1열로 재배치한 임시 구성이다.
 */
@Composable
fun CallSetupPhoneScreen(state: CallSetupUiState, actions: CallSetupActions) {
    AppPage(Modifier.safeDrawingPadding()) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            AppMascot(MascotFace.Smile, width = 120.dp)
        }
        AppPageHeader(CALL_SETUP_TITLE, subtitle = CALL_SETUP_SUBTITLE)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            state.items.forEach { CallSetupRow(it, onEnable = { actions.onEnable(it.requirement) }) }
        }
        AppButton(
            if (state.ready) "완료" else "필수 설정을 켜면 완료할 수 있어요",
            actions.onDone, enabled = state.ready,
        )
    }
}

@PreviewPhone
@Composable
private fun CallSetupPhonePreview() {
    ChapssalddeokTheme(AppFormFactor.Phone) { CallSetupPhoneScreen(sampleCallSetupState, CallSetupActions()) }
}

@PreviewPhone
@Composable
private fun CallSetupPhoneReadyPreview() {
    ChapssalddeokTheme(AppFormFactor.Phone) { CallSetupPhoneScreen(readyCallSetupState, CallSetupActions()) }
}
