package moe.misakachan.chapssalddeok.presentation.login

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import moe.misakachan.chapssalddeok.R
import moe.misakachan.chapssalddeok.ui.component.*
import moe.misakachan.chapssalddeok.ui.theme.*

enum class AuthStage { Welcome, Login, Signup }

/** Figma B01/B02/B03. 이메일·비밀번호와 Google 로그인은 [LoginActions]로 넘겨 Firebase 인증에 쓴다. */
@Composable
fun AuthFlowScreen(actions: LoginActions, initialStage: AuthStage = AuthStage.Welcome) {
    var stage by rememberSaveable { mutableStateOf(initialStage) }
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var consent by rememberSaveable { mutableStateOf(false) }
    var showTerms by rememberSaveable { mutableStateOf(false) }
    val scroll = rememberScrollState()
    LaunchedEffect(stage) { scroll.scrollTo(0); actions.onClearError() }
    val busy = actions.auth.busy
    if (showTerms) androidx.compose.material3.AlertDialog(
        onDismissRequest = { showTerms = false },
        title = { Text("이용 및 개인정보 안내") },
        text = { Text("가입 시 입력한 이름과 이메일은 계정을 만들고 면접 기록을 내 계정에 저장하는 데 사용해요. 비밀번호는 인증 서비스(Firebase)에서만 안전하게 보관하며 서비스 서버에는 저장하지 않아요.") },
        confirmButton = { AppButton("닫기", { showTerms = false }) },
    )
    val tablet = AppTheme.formFactor == AppFormFactor.Tablet
    BackHandler(stage != AuthStage.Welcome) { stage = AuthStage.Welcome }
    if (!tablet && stage == AuthStage.Welcome) {
        PhoneWelcomeScreen(onLogin = { stage = AuthStage.Login })
        return
    }

    val intro: @Composable () -> Unit = {
        Column(Modifier.fillMaxWidth().background(AppTheme.colors.primarySoft, RoundedCornerShape(28.dp))
            .padding(40.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
            Text("MY INTERVIEW STUDIO", style = AppTheme.typography.eyebrow, color = AppTheme.colors.textPrimary)
            Text(if (stage == AuthStage.Welcome) "외운 답변 말고,\n나만의 이야기를 들려주세요." else "첫 면접의 떨림을,\n나다운 자신감으로.",
                style = AppTheme.typography.headline.copy(fontSize = 38.sp, lineHeight = 56.sp),
                color = AppTheme.colors.textPrimary)
            Text("내 경험을 읽는 AI 면접관과 연습하고,\n답변부터 말하기 습관까지 차근차근 돌아보세요.", style = AppTheme.typography.body, color = AppTheme.colors.textSecondary)
            Row(Modifier.fillMaxWidth().padding(vertical = 28.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("질문은 내 경험에서,\n답변은 내 목소리로.", style = AppTheme.typography.title, color = AppTheme.colors.textPrimary)
                    Text("이력서 기반 질문 · 꼬리질문 · 맞춤 피드백", style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
                }
                InterviewHeroIllustration(200.dp)
            }
            AppCard(padding = 20.dp) {
                Text("완벽한 답변보다, 나다운 한마디부터.", style = AppTheme.typography.bodyStrong, color = AppTheme.colors.textPrimary)
                Text("작은 연습이 쌓여 면접의 자신감이 돼요.", style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
            }
        }
    }
    val form: @Composable () -> Unit = {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Text(when (stage) { AuthStage.Welcome -> "나를 더 잘 말하는 연습"; AuthStage.Login -> "다시 만나서 반가워요"; AuthStage.Signup -> "나만의 면접 준비를 시작해요" },
                style = AppTheme.typography.headline, color = AppTheme.colors.textPrimary)
            Text(when (stage) { AuthStage.Welcome -> "찹쌀떡과 함께 준비하는 면접,\n세 단계면 시작할 수 있어요."; AuthStage.Login -> "로그인하고 나의 면접 연습을 이어가세요."; AuthStage.Signup -> "계정을 만들고 나다운 답변을 찾아보세요." },
                style = AppTheme.typography.body, color = AppTheme.colors.textSecondary)
            if (stage == AuthStage.Welcome) {
                loginSteps.forEach { LoginStepRow(it) }
                AppButton("로그인하고 시작하기", { stage = AuthStage.Login })
                AppButton("회원가입", { stage = AuthStage.Signup }, variant = AppButtonVariant.Secondary)
                AuthError(actions.auth.error)
                AppButton("Google로 계속하기", actions.onGoogle, variant = AppButtonVariant.Soft, enabled = !busy, loading = busy)
            } else {
                if (stage == AuthStage.Signup) AppTextField(name, { name = it }, label = "이름", placeholder = "이름을 입력해주세요", enabled = !busy)
                AppTextField(email, { email = it }, label = "이메일", placeholder = "이메일 주소를 입력해주세요", enabled = !busy)
                AppTextField(password, { password = it }, label = "비밀번호", placeholder = "비밀번호를 입력해주세요", enabled = !busy,
                    visualTransformation = PasswordVisualTransformation())
                if (!tablet && stage == AuthStage.Signup) AppButton("이용 및 개인정보 안내 보기", { showTerms = true }, variant = AppButtonVariant.Text)
                if (stage == AuthStage.Signup) AppCheckboxRow("[필수] 이용약관 및 개인정보 수집·이용에 동의해요.", consent, { consent = it },
                    description = "계정 생성과 면접 기록 저장을 위해 이름과 이메일을 사용해요.")
                AuthError(actions.auth.error)
                AppButton(if (stage == AuthStage.Signup) "동의하고 회원가입" else "로그인", {
                    if (stage == AuthStage.Signup) actions.onEmailSignup(name, email, password, consent)
                    else actions.onEmailLogin(email, password)
                }, enabled = !busy, loading = busy)
                if (stage == AuthStage.Login) AppButton("Google로 계속하기", actions.onGoogle, variant = AppButtonVariant.Soft, enabled = !busy)
                AppButton(if (stage == AuthStage.Signup) "이미 계정이 있나요? 로그인" else "아직 계정이 없나요? 회원가입",
                    { stage = if (stage == AuthStage.Signup) AuthStage.Login else AuthStage.Signup }, variant = AppButtonVariant.Text, enabled = !busy)
            }
        }
    }
    Column(Modifier.fillMaxSize().background(AppTheme.colors.background).safeDrawingPadding()
        .imePadding().verticalScroll(scroll).padding(horizontal = if (tablet) 56.dp else 20.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(36.dp)) {
        AppLogo()
        if (tablet) Row(horizontalArrangement = Arrangement.spacedBy(80.dp), verticalAlignment = Alignment.Top) {
            Box(Modifier.weight(1.36f)) { intro() }
            Box(Modifier.weight(1f).padding(top = 40.dp)) { form() }
        } else {
            form()
        }
    }
}

@Composable
private fun PhoneWelcomeScreen(onLogin: () -> Unit) {
    Column(
        Modifier.fillMaxSize()
            .background(AppTheme.colors.background)
            .safeDrawingPadding()
            .padding(horizontal = 20.dp),
    ) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
        ) {
            AppLogo()
            InterviewHeroIllustration(152.dp)
            Text(
                "내 이력서로 면접을 연습해요",
                style = AppTheme.typography.headline,
                color = AppTheme.colors.textPrimary,
                textAlign = TextAlign.Center,
            )
        }

        AppButton(
            "로그인하고 시작하기",
            onLogin,
            modifier = Modifier.padding(vertical = 12.dp),
        )
    }
}

/** 로그인·가입 실패 안내(서버/Firebase 오류 메시지 그대로). */
@Composable
private fun AuthError(message: String?) {
    if (message != null) Text(message, style = AppTheme.typography.bodySmall, color = AppTheme.colors.error)
}
