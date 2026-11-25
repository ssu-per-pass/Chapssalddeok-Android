package moe.misakachan.chapssalddeok.presentation.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

/** 로그인 화면의 동작. 개발용 화면 이동([onConnectionCheck], [onComponentGallery])은 개발 중에만 보인다. */
data class LoginActions(
    val auth: AuthUiState = AuthUiState(),
    val onEmailLogin: (email: String, password: String) -> Unit = { _, _ -> },
    val onEmailSignup: (name: String, email: String, password: String, consent: Boolean) -> Unit = { _, _, _, _ -> },
    val onGoogle: () -> Unit = {},
    val onClearError: () -> Unit = {},
    val onLogin: () -> Unit = {},
    val onConnectionCheck: () -> Unit = {},
    val onComponentGallery: () -> Unit = {},
)

/** 화면 종류에 맞는 로그인(온보딩) 화면. 상태와 동작은 [LoginActions]로 받는다. */
@Composable
fun LoginScreen(actions: LoginActions) {
    AuthFlowScreen(actions)
}

/** [AuthViewModel]을 붙인 로그인 화면. 로그인에 성공하면 [onSignedIn]을 한 번 부른다. */
@Composable
fun LoginRoute(actions: LoginActions, onSignedIn: () -> Unit, viewModel: AuthViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val signedIn = state.user != null
    LaunchedEffect(signedIn) { if (signedIn) onSignedIn() }
    LoginScreen(actions.copy(
        auth = state,
        onEmailLogin = viewModel::login,
        onEmailSignup = viewModel::signup,
        onGoogle = { viewModel.googleSignIn(context) }, // Context는 호출 때만 넘기고 저장하지 않는다.
        onClearError = viewModel::clearError,
    ))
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
