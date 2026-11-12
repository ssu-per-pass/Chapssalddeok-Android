package moe.misakachan.chapssalddeok.presentation.login

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import moe.misakachan.chapssalddeok.ui.component.AppButton
import moe.misakachan.chapssalddeok.ui.component.AppScaffold
import moe.misakachan.chapssalddeok.ui.component.BodyText
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

/** 와이어프레임. 실제 Google 로그인(Firebase)은 연동 단계에서 [onLogin] 안에 붙인다. */
@Composable
fun LoginScreen(onLogin: () -> Unit) {
    AppScaffold(title = "로그인") {
        BodyText("이력서 기반 AI 모의 면접. 로그인하면 면접 기록이 저장됩니다.")
        AppButton("Google로 시작하기", onLogin)
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenPreview() {
    ChapssalddeokTheme { LoginScreen(onLogin = {}) }
}
