package moe.misakachan.chapssalddeok.presentation.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.component.AppButton
import moe.misakachan.chapssalddeok.ui.component.AppButtonSize
import moe.misakachan.chapssalddeok.ui.component.AppButtonVariant
import moe.misakachan.chapssalddeok.ui.component.AppLogo
import moe.misakachan.chapssalddeok.ui.component.AppMascot
import moe.misakachan.chapssalddeok.ui.component.AppPage
import moe.misakachan.chapssalddeok.ui.component.MascotFace
import moe.misakachan.chapssalddeok.ui.preview.PreviewPhone
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

/**
 * 폰 로그인: 위에서 아래로 한 줄. 소개 패널은 줄이고 시작 버튼을 먼저 보이게 했다.
 * 폰용 시안이 아직 없어서 태블릿 시안을 1열로 재배치한 임시 구성이다.
 */
@Composable
fun LoginPhoneScreen(actions: LoginActions) {
    val colors = AppTheme.colors
    AppPage(Modifier.safeDrawingPadding()) {
        AppLogo()
        Column(
            Modifier.fillMaxWidth().background(colors.primarySoft, RoundedCornerShape(24.dp)).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("MY INTERVIEW STUDIO", style = AppTheme.typography.eyebrow, color = colors.textPrimary)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("외운 답변 말고,\n나만의 이야기를\n들려주세요.", Modifier.weight(1f), style = AppTheme.typography.headline, color = colors.textPrimary)
                AppMascot(MascotFace.Smile, width = 96.dp)
            }
            Text("내 경험을 읽는 AI 면접관과 연습하고, 답변부터 말하기 습관까지 돌아보세요.", style = AppTheme.typography.bodySmall, color = colors.textSecondary)
        }
        AppButton("Google로 시작하기", actions.onLogin)
        Text("로그인 후 서비스를 이용할 수 있어요.", style = AppTheme.typography.caption, color = colors.textSecondary)
        Text("세 단계면 시작할 수 있어요", style = AppTheme.typography.subtitle, color = colors.textPrimary)
        loginSteps.forEach { LoginStepRow(it) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppButton("서버 연결 확인", actions.onConnectionCheck, variant = AppButtonVariant.Text, size = AppButtonSize.Small, fullWidth = false)
            AppButton("컴포넌트 갤러리", actions.onComponentGallery, variant = AppButtonVariant.Text, size = AppButtonSize.Small, fullWidth = false)
        }
    }
}

@PreviewPhone
@Composable
private fun LoginPhonePreview() {
    ChapssalddeokTheme(AppFormFactor.Phone) { LoginPhoneScreen(LoginActions()) }
}
