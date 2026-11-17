package moe.misakachan.chapssalddeok.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.R
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

/** 찹쌀떡 마스코트 표정(벡터). AI 면접관 얼굴 설정과 빈 화면·오류 화면에 쓴다. */
enum class MascotFace(@DrawableRes val image: Int) {
    Smile(R.drawable.mascot_face_smile),
    SmileSoft(R.drawable.mascot_face_smile_soft),
    Calm(R.drawable.mascot_face_calm),
    Chewing(R.drawable.mascot_face_chewing),
    Surprised(R.drawable.mascot_face_surprised),
    Worried(R.drawable.mascot_face_worried),
    Cry(R.drawable.mascot_face_cry),
    SmallSmile(R.drawable.mascot_face_small_smile),
    SmallYum(R.drawable.mascot_face_small_yum),
    SmallCalm(R.drawable.mascot_face_small_calm),
    SmallSurprised(R.drawable.mascot_face_small_surprised),
    SmallWorried(R.drawable.mascot_face_small_worried),
    SmallCry(R.drawable.mascot_face_small_cry),
    SmallWink(R.drawable.mascot_face_small_wink),
}

/** 합격(찹쌀떡)/불합격(미역국) 판정 일러스트. */
enum class VerdictArt(@DrawableRes val image: Int) {
    PassSmile(R.drawable.mascot_pass_smile),
    PassCheer(R.drawable.mascot_pass_cheer),
    Fail(R.drawable.mascot_fail_seaweed_soup),
}

@Composable
fun AppMascot(face: MascotFace, modifier: Modifier = Modifier, width: Dp = 80.dp, contentDescription: String? = null) {
    AppIllustration(face.image, modifier.width(width), contentDescription)
}

/** 마스코트 얼굴 + '찹쌀떡' 워드마크. [showTagline]이면 아래에 한 줄 소개를 붙인다. */
@Composable
fun AppLogo(modifier: Modifier = Modifier, showTagline: Boolean = false, height: Dp = 24.dp) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppIllustration(MascotFace.SmileSoft.image, Modifier.size(height * 1.4f, height * 1.1f))
            AppIllustration(
                R.drawable.logo_wordmark,
                Modifier.height(height),
                contentDescription = stringResource(R.string.brand_logo_description),
            )
        }
        if (showTagline) {
            Text(stringResource(R.string.brand_tagline), style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
        }
    }
}
