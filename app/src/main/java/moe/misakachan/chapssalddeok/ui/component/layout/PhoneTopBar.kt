package moe.misakachan.chapssalddeok.ui.component.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.R
import moe.misakachan.chapssalddeok.ui.component.AppIcon
import moe.misakachan.chapssalddeok.ui.component.AppIcons
import moe.misakachan.chapssalddeok.ui.component.AppLogo
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

/** 상태 표시줄 아래에 놓이는 휴대폰 공통 브랜드 및 계정 바. */
@Composable
fun PhoneTopBar(userName: String?, onSettings: () -> Unit, onProfile: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(56.dp).background(AppTheme.colors.background).padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppLogo(height = 21.dp)
        if (userName != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onSettings),
                    contentAlignment = Alignment.Center,
                ) {
                    AppIcon(AppIcons.Settings, tint = AppTheme.colors.textSecondary, size = 22.dp,
                        contentDescription = stringResource(R.string.nav_settings))
                }
                Box(
                    Modifier.size(48.dp).clip(CircleShape)
                        .semantics { contentDescription = "프로필" }
                        .clickable(role = Role.Button, onClick = onProfile),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(Modifier.size(36.dp).background(AppTheme.colors.primarySoft, CircleShape), contentAlignment = Alignment.Center) {
                        Text(userName.trim().take(1), style = AppTheme.typography.bodyStrong.copy(fontWeight = FontWeight.Bold), color = AppTheme.colors.primary)
                    }
                }
            }
        }
    }
}
