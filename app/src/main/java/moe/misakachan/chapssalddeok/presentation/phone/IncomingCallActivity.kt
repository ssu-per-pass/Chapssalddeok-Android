package moe.misakachan.chapssalddeok.presentation.phone

import android.app.KeyguardManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import moe.misakachan.chapssalddeok.data.phone.IncomingCall
import moe.misakachan.chapssalddeok.data.phone.ScheduleLinks
import moe.misakachan.chapssalddeok.ui.component.AppIcon
import moe.misakachan.chapssalddeok.ui.component.AppIcons
import moe.misakachan.chapssalddeok.ui.component.AppMascot
import moe.misakachan.chapssalddeok.ui.component.MascotFace
import moe.misakachan.chapssalddeok.ui.preview.PreviewPhone
import moe.misakachan.chapssalddeok.ui.preview.PreviewTablet
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

/**
 * 걸려 오는 전화면접 화면. 잠금 화면 위에 바로 뜨고 화면을 켠다. 벨소리와 진동은 알림([IncomingCall])이 맡고,
 * 여기서는 받기·거절만 처리한다. [IncomingCall.RING_MILLIS]가 지나면(부재중 처리됨) 스스로 닫힌다.
 */
class IncomingCallActivity : ComponentActivity() {
    private var scheduleId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        scheduleId = intent.getStringExtra(ScheduleLinks.EXTRA_SCHEDULE_ID).orEmpty()
        if (scheduleId.isEmpty()) return finish()
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        enableEdgeToEdge()
        setContent {
            ChapssalddeokTheme {
                IncomingCallScreen(onAnswer = ::answer, onDecline = ::decline)
                LaunchedEffect(Unit) {
                    delay(IncomingCall.RING_MILLIS)
                    finish()
                }
            }
        }
    }

    private fun answer() {
        IncomingCall.dismiss(this, scheduleId)
        // 잠금 화면이면 해제를 요청한다. 해제되면 앱이 이어서 열려 면접이 시작된다.
        getSystemService(KeyguardManager::class.java).requestDismissKeyguard(this, null)
        startActivity(IncomingCall.answerIntent(this, scheduleId))
        finish()
    }

    private fun decline() {
        IncomingCall.dismiss(this, scheduleId)
        finish()
    }
}

/** 전화 화면 본문. 어두운 배경에 마스코트와 큰 받기·거절 버튼. 폰/태블릿 모두 가운데 정렬 한 열로 충분해서 파일을 나누지 않았다. */
@Composable
fun IncomingCallScreen(onAnswer: () -> Unit, onDecline: () -> Unit) {
    val colors = AppTheme.colors
    val pulse by rememberInfiniteTransition(label = "ring").animateFloat(
        initialValue = 1f, targetValue = 1.18f, animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "pulse",
    )
    Column(
        Modifier.fillMaxSize().background(colors.cameraBackground).safeDrawingPadding().padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(24.dp))
        Text("전화면접", style = AppTheme.typography.body, color = colors.primaryMuted)
        Spacer(Modifier.height(8.dp))
        Text("찹쌀떡 면접관", style = AppTheme.typography.headline, color = Color.White, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text("전화가 걸려 오고 있어요", style = AppTheme.typography.body, color = Color.White.copy(alpha = 0.7f))
        Spacer(Modifier.weight(1f))
        Box(contentAlignment = Alignment.Center) {
            Box(Modifier.size(200.dp).scale(pulse).background(colors.primary.copy(alpha = 0.18f), CircleShape))
            Box(Modifier.size(168.dp).background(colors.surface, CircleShape), contentAlignment = Alignment.Center) {
                AppMascot(MascotFace.Smile, width = 120.dp)
            }
        }
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            CallButton("거절", colors.error, onDecline, iconRotation = 135f)
            CallButton("받기", colors.success, onAnswer, iconRotation = 0f)
        }
    }
}

@Composable
private fun CallButton(label: String, color: Color, onClick: () -> Unit, iconRotation: Float) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            Modifier.size(76.dp).background(color, CircleShape).clickable(role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            AppIcon(AppIcons.Call, Modifier.rotate(iconRotation), tint = Color.White, size = 34.dp, contentDescription = label)
        }
        Text(label, style = AppTheme.typography.bodyStrong, color = Color.White)
    }
}

@PreviewPhone
@Composable
private fun IncomingCallPhonePreview() {
    ChapssalddeokTheme(AppFormFactor.Phone) { IncomingCallScreen({}, {}) }
}

@PreviewTablet
@Composable
private fun IncomingCallTabletPreview() {
    ChapssalddeokTheme(AppFormFactor.Tablet) { IncomingCallScreen({}, {}) }
}
