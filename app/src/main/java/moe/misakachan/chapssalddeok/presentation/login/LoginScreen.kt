package moe.misakachan.chapssalddeok.presentation.login

import androidx.compose.runtime.Composable
import moe.misakachan.chapssalddeok.ui.component.AppButton
import moe.misakachan.chapssalddeok.ui.component.AppScaffold
import moe.misakachan.chapssalddeok.ui.component.AppSecondaryButton
import moe.misakachan.chapssalddeok.ui.component.BodyText
import moe.misakachan.chapssalddeok.ui.preview.TabletPhonePreview
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

/** 와이어프레임. 실제 Google 로그인(Firebase)은 연동 단계에서 [onLogin] 안에 붙인다. */
@Composable
fun LoginScreen(onLogin: () -> Unit, onConnectionCheck: () -> Unit = {}, onComponentGallery: () -> Unit = {}) {
    AppScaffold(title = "로그인") {
        BodyText("이력서 기반 AI 모의 면접. 로그인하면 면접 기록이 저장됩니다.")
        AppButton("Google로 시작하기", onLogin)
        AppSecondaryButton("서버 연결 확인(개발용)", onConnectionCheck)
        AppSecondaryButton("컴포넌트 갤러리(개발용)", onComponentGallery)
    }
}

@TabletPhonePreview
@Composable
private fun LoginScreenPreview() {
    ChapssalddeokTheme { LoginScreen(onLogin = {}) }
}
