package moe.misakachan.chapssalddeok.presentation.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import moe.misakachan.chapssalddeok.ui.preview.PreviewTablet
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

/** 태블릿·폴더블 로그인: 왼쪽 소개 패널 + 오른쪽 시작 영역. 디자인 `B01 · 온보딩`을 따른다. */
@Composable
fun LoginTabletScreen(actions: LoginActions) {
    val colors = AppTheme.colors
    AppPage(Modifier.safeDrawingPadding()) {
        AppLogo()
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(48.dp)) {
            Column(
                Modifier
                    .weight(1f)
                    .background(colors.primarySoft, RoundedCornerShape(32.dp))
                    .padding(48.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Text("MY INTERVIEW STUDIO", style = AppTheme.typography.eyebrow, color = colors.textPrimary)
                Text("외운 답변 말고,\n나만의 이야기를 들려주세요.", style = AppTheme.typography.headline, color = colors.textPrimary)
                Text("내 경험을 읽는 AI 면접관과 연습하고,\n답변부터 말하기 습관까지 차근차근 돌아보세요.", style = AppTheme.typography.body, color = colors.textSecondary)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("질문은 내 경험에서,\n답변은 내 목소리로.", style = AppTheme.typography.title, color = colors.textPrimary)
                        Text("이력서 기반 질문 · 꼬리질문 · 맞춤 피드백", style = AppTheme.typography.caption, color = colors.textSecondary)
                    }
                    AppMascot(MascotFace.Smile, width = 150.dp)
                }
                Column(
                    Modifier.fillMaxWidth().background(colors.surface, RoundedCornerShape(16.dp)).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text("완벽한 답변보다, 나다운 한마디부터.", style = AppTheme.typography.bodyStrong, color = colors.textPrimary)
                    Text("작은 연습이 쌓여 면접의 자신감이 돼요.", style = AppTheme.typography.caption, color = colors.textSecondary)
                }
            }
            Column(Modifier.weight(1f).padding(top = 48.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
                Text("나를 더 잘 말하는 연습", style = AppTheme.typography.headline, color = colors.textPrimary)
                Text("찹쌀떡과 함께 준비하는 면접,\n세 단계면 시작할 수 있어요.", style = AppTheme.typography.body, color = colors.textSecondary)
                Spacer(Modifier.height(8.dp))
                loginSteps.forEach { LoginStepRow(it) }
                Spacer(Modifier.height(8.dp))
                AppButton("Google로 시작하기", actions.onLogin)
                Text("로그인 후 서비스를 이용할 수 있어요.", style = AppTheme.typography.caption, color = colors.textSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppButton("서버 연결 확인", actions.onConnectionCheck, variant = AppButtonVariant.Text, size = AppButtonSize.Small, fullWidth = false)
                    AppButton("컴포넌트 갤러리", actions.onComponentGallery, variant = AppButtonVariant.Text, size = AppButtonSize.Small, fullWidth = false)
                }
            }
        }
    }
}

@PreviewTablet
@Composable
private fun LoginTabletPreview() {
    ChapssalddeokTheme(AppFormFactor.Tablet) { LoginTabletScreen(LoginActions()) }
}
