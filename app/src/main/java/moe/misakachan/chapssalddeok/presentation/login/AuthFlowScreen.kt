package moe.misakachan.chapssalddeok.presentation.login

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.ui.text.font.FontWeight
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
import moe.misakachan.chapssalddeok.ui.component.layout.PhoneTopBar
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
        PhoneWelcomeScreen(onLogin = { stage = AuthStage.Login }, onSignup = { stage = AuthStage.Signup }, onGoogle = actions.onGoogle, busy = busy, error = actions.auth.error)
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
        if (!tablet && stage == AuthStage.Login) {
            PhoneLoginForm(email, { email = it }, password, { password = it }, actions, busy, { stage = AuthStage.Signup })
        } else Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(30.dp)) {
            if (!tablet && stage == AuthStage.Signup) {
                Column(Modifier.padding(bottom = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("나만의 면접 준비를 시작해요", style = AppTheme.typography.headline, color = AppTheme.colors.textPrimary)
                    Text("계정을 만들고 나다운 답변을 찾아보세요.", style = AppTheme.typography.body, color = AppTheme.colors.textSecondary)
                }
            } else {
            Text(when (stage) { AuthStage.Welcome -> "나를 더 잘 말하는 연습"; AuthStage.Login -> "다시 만나서 반가워요"; AuthStage.Signup -> "나만의 면접 준비를 시작해요" },
                style = AppTheme.typography.headline, color = AppTheme.colors.textPrimary)
            Text(when (stage) { AuthStage.Welcome -> "찹쌀떡과 함께 준비하는 면접,\n세 단계면 시작할 수 있어요."; AuthStage.Login -> "로그인하고 나의 면접 연습을 이어가세요."; AuthStage.Signup -> "계정을 만들고 나다운 답변을 찾아보세요." },
                style = AppTheme.typography.body, color = AppTheme.colors.textSecondary)
            }
            if (stage == AuthStage.Welcome) {
                loginSteps.forEach { LoginStepRow(it) }
                AppButton("로그인하고 시작하기", { stage = AuthStage.Login })
                AppButton("회원가입", { stage = AuthStage.Signup }, variant = AppButtonVariant.Secondary)
                AuthError(actions.auth.error)
                AppButton("Google로 계속하기", actions.onGoogle, variant = AppButtonVariant.Soft, enabled = !busy, loading = busy)
            } else {
                if (!tablet && stage == AuthStage.Signup) {
                    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        AppTextField(name, { name = it }, label = "이름", placeholder = "이름을 입력해주세요", enabled = !busy)
                        AppTextField(email, { email = it }, label = "이메일", placeholder = "이메일 주소를 입력해주세요", enabled = !busy)
                        AppTextField(password, { password = it }, label = "비밀번호", placeholder = "비밀번호를 입력해주세요", enabled = !busy,
                            visualTransformation = PasswordVisualTransformation())
                    }
                } else {
                    if (stage == AuthStage.Signup) AppTextField(name, { name = it }, label = "이름", placeholder = "이름을 입력해주세요", enabled = !busy)
                    AppTextField(email, { email = it }, label = "이메일", placeholder = "이메일 주소를 입력해주세요", enabled = !busy)
                    AppTextField(password, { password = it }, label = "비밀번호", placeholder = "비밀번호를 입력해주세요", enabled = !busy,
                        visualTransformation = PasswordVisualTransformation())
                }
                if (stage == AuthStage.Signup) {
                    if (tablet) {
                        AppCheckboxRow("[필수] 이용약관 및 개인정보 수집·이용에 동의해요.", consent, { consent = it },
                            description = "계정 생성과 면접 기록 저장을 위해 이름과 이메일을 사용해요.")
                    } else {
                        Column(Modifier.padding(vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            AppCheckboxRow("[필수] 이용약관 및 개인정보 수집·이용에 동의해요.", consent, { consent = it }, enabled = !busy)
                            Text("이용 및 개인정보 안내 보기", Modifier.padding(start = 36.dp).clickable(enabled = !busy) { showTerms = true }, style = AppTheme.typography.label, color = AppTheme.colors.textSecondary)
                        }
                    }
                }
                AuthError(actions.auth.error)
                AppButton(if (stage == AuthStage.Signup) "회원가입" else "로그인", {
                    if (stage == AuthStage.Signup) actions.onEmailSignup(name, email, password, consent)
                    else actions.onEmailLogin(email, password)
                }, enabled = !busy, loading = busy)
                if (!tablet && stage == AuthStage.Login) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        PhoneGoogleButton(actions.onGoogle, busy)
                        PhoneSignupLink({ stage = AuthStage.Signup }, busy)
                    }
                } else if (!tablet && stage == AuthStage.Signup) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        PhoneAuthLink("이미 계정이 있나요?  로그인", { stage = AuthStage.Login }, busy)
                    }
                } else {
                    if (stage == AuthStage.Login) AppButton("Google로 계속하기", actions.onGoogle, variant = AppButtonVariant.Soft, enabled = !busy)
                    AppButton(if (stage == AuthStage.Signup) "이미 계정이 있나요? 로그인" else "아직 계정이 없나요? 회원가입",
                        { stage = if (stage == AuthStage.Signup) AuthStage.Login else AuthStage.Signup }, variant = AppButtonVariant.Text, enabled = !busy)
                }
            }
        }
    }
    if (tablet) {
        Column(Modifier.fillMaxSize().background(AppTheme.colors.background).safeDrawingPadding()
            .imePadding().verticalScroll(scroll).padding(horizontal = 56.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(36.dp)) {
            AppLogo()
            Row(horizontalArrangement = Arrangement.spacedBy(80.dp), verticalAlignment = Alignment.Top) {
                Box(Modifier.weight(1.36f)) { intro() }
                Box(Modifier.weight(1f).padding(top = 40.dp)) { form() }
            }
        }
    } else {
        Column(Modifier.fillMaxSize().background(AppTheme.colors.background).safeDrawingPadding().imePadding()) {
            PhoneTopBar(userName = null, onSettings = {}, onProfile = {})
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll).padding(horizontal = 24.dp, vertical = 50.dp)) {
                form()
            }
        }
    }
}

@Composable
private fun PhoneLoginForm(
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    actions: LoginActions,
    busy: Boolean,
    onSignup: () -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        Text("다시 만나서 반가워요", style = AppTheme.typography.headline, color = AppTheme.colors.textPrimary)
        Spacer(Modifier.height(10.dp))
        Text("로그인하고 나의 면접 연습을 이어가세요.", style = AppTheme.typography.body, color = AppTheme.colors.textSecondary)
        Spacer(Modifier.height(30.dp))
        AppTextField(email, onEmailChange, label = "이메일", placeholder = "이메일 주소를 입력해주세요", enabled = !busy)
        Spacer(Modifier.height(20.dp))
        AppTextField(password, onPasswordChange, label = "비밀번호", placeholder = "비밀번호를 입력해주세요", enabled = !busy,
            visualTransformation = PasswordVisualTransformation())
        Spacer(Modifier.height(50.dp))
        if (actions.auth.error != null) {
            AuthError(actions.auth.error)
            Spacer(Modifier.height(8.dp))
        }
        AppButton("로그인", { actions.onEmailLogin(email, password) }, enabled = !busy, loading = busy)
        Spacer(Modifier.height(12.dp))
        PhoneGoogleButton(actions.onGoogle, busy)
        Spacer(Modifier.height(14.dp))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { PhoneSignupLink(onSignup, busy) }
    }
}
@Composable
private fun PhoneWelcomeScreen(onLogin: () -> Unit, onSignup: () -> Unit, onGoogle: () -> Unit, busy: Boolean, error: String?) {
    val pager = rememberPagerState(pageCount = { 4 })
    val titles = listOf("나를 더 잘 말하는 연습", "내 경험을 담은 이력서", "실전처럼 이어지는 대화", "다음 연습을 위한 피드백")
    val descriptions = listOf("찹쌀떡과 함께 준비하는 면접,\n세 단계면 시작할 수 있어요.", "프로젝트와 경험을 알려주면\n질문이 달라져요.", "AI의 질문에 답하며\n나만의 답변을 찾아보세요.", "답변과 말하기 습관을 돌아보며 성장해요.")
    val faces = listOf(MascotFace.SmallSmile, MascotFace.SmallYum, MascotFace.SmallCalm, MascotFace.SmallSurprised)
    Column(Modifier.fillMaxSize().background(AppTheme.colors.background).safeDrawingPadding().padding(horizontal = 24.dp, vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(state = pager, modifier = Modifier.weight(1f).fillMaxWidth()) { index ->
            Column(Modifier.fillMaxSize().padding(bottom = 100.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                Box(Modifier.width(280.dp).height(170.dp), contentAlignment = Alignment.BottomCenter) {
                    Image(painterResource(faces[index].image), contentDescription = null, modifier = Modifier.size(188.dp, 142.dp))
                    when (index) {
                        1 -> Image(painterResource(R.drawable.onboading_file), null, Modifier.align(Alignment.TopEnd).size(56.dp))
                        2 -> Image(painterResource(R.drawable.onboarding_mic), null, Modifier.align(Alignment.BottomEnd).offset(x = 8.dp, y = 8.dp).size(56.dp))
                        3 -> Image(painterResource(R.drawable.onboarding_book), null, Modifier.align(Alignment.TopStart).offset(y = 40.dp).size(56.dp))
                    }
                }
                Spacer(Modifier.height(32.dp))
                Text(titles[index], fontFamily = Pretendard, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 42.sp, textAlign = TextAlign.Center, color = AppTheme.colors.textPrimary)
                Spacer(Modifier.height(8.dp))
                Text(descriptions[index], fontFamily = Pretendard, fontSize = 18.sp, lineHeight = 27.sp, textAlign = TextAlign.Center, color = AppTheme.colors.textSecondary)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(4) { dot -> Box(Modifier.size(10.dp).background(if (dot == pager.currentPage) AppTheme.colors.primaryLight else AppTheme.colors.border, CircleShape)) }
        }
        Spacer(Modifier.height(48.dp))
        AuthError(error)
        AppButton("로그인하고 시작하기", onLogin, enabled = !busy)
        Spacer(Modifier.height(12.dp))
        PhoneGoogleButton(onGoogle, busy)
        Spacer(Modifier.height(14.dp))
        PhoneSignupLink(onSignup, busy)
    }
}
@Composable
private fun PhoneGoogleButton(onGoogle: () -> Unit, busy: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(12.dp))
            .background(AppTheme.colors.surface).border(1.dp, AppTheme.colors.borderStrong, RoundedCornerShape(12.dp))
            .clickable(enabled = !busy, onClick = onGoogle),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (busy) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
        else {
            Image(painterResource(R.drawable.google_sign_in), contentDescription = null, modifier = Modifier.size(20.dp))
            Text("Google로 계속하기", style = AppTheme.typography.button, color = AppTheme.colors.textPrimary)
        }
    }
}

@Composable
private fun PhoneSignupLink(onSignup: () -> Unit, busy: Boolean) {
    PhoneAuthLink("아직 계정이 없나요?  회원가입", onSignup, busy)
}

@Composable
private fun PhoneAuthLink(text: String, onClick: () -> Unit, busy: Boolean) {
    Text(text, Modifier.clickable(enabled = !busy, onClick = onClick).padding(4.dp), style = AppTheme.typography.label, color = AppTheme.colors.textSecondary)
}
/** 로그인·가입 실패 안내(서버/Firebase 오류 메시지 그대로). */
@Composable
private fun AuthError(message: String?) {
    if (message != null) Text(message, style = AppTheme.typography.bodySmall, color = AppTheme.colors.error)
}
