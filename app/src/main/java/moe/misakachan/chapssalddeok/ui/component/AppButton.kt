package moe.misakachan.chapssalddeok.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

/** 버튼 모양. Primary=주 행동(주황), Secondary=테두리, Soft=옅은 면, Text=글자만. */
enum class AppButtonVariant { Primary, Secondary, Soft, Text }

enum class AppButtonSize { Large, Small }

/**
 * 디자인의 기본 버튼. 옵션은 모두 매개변수로 고른다.
 *
 * @param variant 버튼 모양
 * @param size 높이와 글자 크기(Large=화면 하단 주 버튼, Small=카드 안 보조 버튼)
 * @param loading true면 글자 대신 진행 표시를 보이고 눌리지 않는다
 * @param fullWidth true면 가로를 꽉 채우고, false면 내용 크기만큼만 차지한다
 * @param leadingIcon 글자 앞 아이콘(res/drawable)
 * @param trailingIcon 글자 뒤 아이콘
 * @param textColor 지정하면 버튼 글자 색상을 덮어쓴다
 */
@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: AppButtonVariant = AppButtonVariant.Primary,
    size: AppButtonSize = AppButtonSize.Large,
    enabled: Boolean = true,
    loading: Boolean = false,
    fullWidth: Boolean = true,
    @DrawableRes leadingIcon: Int? = null,
    @DrawableRes trailingIcon: Int? = null,
    textColor: Color? = null,
) {
    val colors = AppTheme.colors
    val dimens = AppTheme.dimens
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val active = enabled && !loading

    val container: Color
    val content: Color
    var border: Color? = null
    when (variant) {
        AppButtonVariant.Primary -> if (enabled) {
            container = if (pressed) colors.primaryPressed else colors.primary
            content = colors.textOnPrimary
        } else {
            container = colors.primarySoft
            content = colors.primary
            border = colors.primaryBorder
        }
        AppButtonVariant.Secondary -> {
            container = if (pressed) colors.surfaceSoft else colors.surface
            content = if (enabled) colors.textBody else colors.textHint
            border = if (enabled) colors.borderFocus else colors.border
        }
        AppButtonVariant.Soft -> {
            container = if (pressed) colors.surfaceMuted else colors.surfaceSoft
            content = if (enabled) colors.textPrimary else colors.textBody // 비활성이어도 상태 글자('질문 재생 중')는 읽혀야 한다
        }
        AppButtonVariant.Text -> {
            container = if (pressed) colors.primarySoft else Color.Transparent
            content = if (enabled) colors.primary else colors.textHint
        }
    }

    val shape = RoundedCornerShape(dimens.controlRadius)
    val height = if (size == AppButtonSize.Large) dimens.buttonHeight else dimens.buttonHeightSmall
    val textStyle = if (size == AppButtonSize.Large) AppTheme.typography.button else AppTheme.typography.buttonSmall

    Row(
        modifier = modifier
            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
            .defaultMinSize(minHeight = height)
            .clip(shape)
            .background(container, shape)
            .then(if (border != null) Modifier.border(BorderStroke(1.dp, border), shape) else Modifier)
            .clickable(interactionSource = interaction, indication = null, enabled = active, role = Role.Button, onClick = onClick)
            .padding(horizontal = if (size == AppButtonSize.Large) 24.dp else 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(18.dp), color = content, strokeWidth = 2.dp)
        } else {
            if (leadingIcon != null) AppIcon(leadingIcon, tint = content, size = 20.dp)
            Text(text, style = textStyle, color = textColor ?: content)
            if (trailingIcon != null) AppIcon(trailingIcon, tint = content, size = 20.dp)
        }
    }
}

/** 기존 화면 호환용. [AppButton]의 Secondary 모양. */
@Composable
fun AppSecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    AppButton(text, onClick, modifier, variant = AppButtonVariant.Secondary, enabled = enabled)
}
