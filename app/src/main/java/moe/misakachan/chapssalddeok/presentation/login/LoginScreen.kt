package moe.misakachan.chapssalddeok.presentation.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

/** 로그인 화면의 동작. 개발용 화면 이동([onConnectionCheck], [onComponentGallery])은 개발 중에만 보인다. */
data class LoginActions(
    val onLogin: () -> Unit = {},
    val onConnectionCheck: () -> Unit = {},
    val onComponentGallery: () -> Unit = {},
)

/** 화면 종류에 맞는 로그인(온보딩) 화면을 고른다. 실제 Google 로그인(Firebase)은 [LoginActions.onLogin] 안에 붙인다. */
@Composable
fun LoginScreen(actions: LoginActions) {
    when (AppTheme.formFactor) {
        AppFormFactor.Tablet -> LoginTabletScreen(actions)
        AppFormFactor.Phone -> LoginPhoneScreen(actions)
    }
}

/** 이 앱이 하는 일을 세 단계로 소개하는 글(두 화면이 같은 문구를 쓴다). */
internal data class LoginStep(val number: String, val title: String, val description: String)

internal val loginSteps = listOf(
    LoginStep("01", "내 경험을 담은 이력서", "프로젝트와 경험을 알려주면 질문이 달라져요."),
    LoginStep("02", "실전처럼 이어지는 대화", "AI의 질문에 답하며 나만의 답변을 찾아보세요."),
    LoginStep("03", "다음 연습을 위한 피드백", "답변과 말하기 습관을 돌아보며 성장해요."),
)

@Composable
internal fun LoginStepRow(step: LoginStep, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
        Text(step.number, Modifier.width(32.dp), style = AppTheme.typography.title, color = AppTheme.colors.primary)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(step.title, style = AppTheme.typography.subtitle, color = AppTheme.colors.textPrimary)
            Text(step.description, style = AppTheme.typography.bodySmall, color = AppTheme.colors.textSecondary)
        }
    }
}
