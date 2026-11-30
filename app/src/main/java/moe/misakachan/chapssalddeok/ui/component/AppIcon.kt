package moe.misakachan.chapssalddeok.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import moe.misakachan.chapssalddeok.R
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

/** 디자인에서 뽑은 24dp 단색 아이콘(res/drawable/ic_*). 색은 [AppIcon]의 tint로 칠한다. */
object AppIcons {
    @DrawableRes val Settings = R.drawable.ic_settings
    @DrawableRes val Document = R.drawable.ic_document
    @DrawableRes val ChevronDown = R.drawable.ic_chevron_down
    @DrawableRes val ChevronRight = R.drawable.ic_chevron_right
    @DrawableRes val Camera = R.drawable.ic_camera
    @DrawableRes val Check = R.drawable.ic_check
    @DrawableRes val Mic = R.drawable.ic_mic
    @DrawableRes val NavHome = R.drawable.ic_nav_home
    @DrawableRes val NavInterview = R.drawable.ic_nav_interview
    @DrawableRes val NavResume = R.drawable.ic_nav_resume
    @DrawableRes val NavHistory = R.drawable.ic_nav_history
    @DrawableRes val NavPhone = R.drawable.ic_nav_phone
    @DrawableRes val Call = R.drawable.ic_call
}

@Composable
fun AppIcon(
    @DrawableRes icon: Int,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    size: Dp = AppTheme.dimens.iconSize,
    contentDescription: String? = null,
) {
    Icon(painterResource(icon), contentDescription, modifier.size(size), tint)
}

/** 색을 입히지 않고 그림 그대로 보여주는 일러스트(마스코트 등). */
@Composable
fun AppIllustration(
    @DrawableRes image: Int,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    contentScale: ContentScale = ContentScale.Fit,
) {
    Image(painterResource(image), contentDescription, modifier, contentScale = contentScale)
}
