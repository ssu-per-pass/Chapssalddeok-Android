package moe.misakachan.chapssalddeok.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

/** 입력창 바탕. Outlined=흰 바탕, Filled=옅은 면(이미 채워진 값 위주의 입력). */
enum class AppFieldStyle { Outlined, Filled }

/**
 * 디자인의 한 줄/여러 줄 입력창.
 *
 * @param label 입력창 위 라벨
 * @param supportingText 입력창 아래 안내. [isError]이면 오류 색으로 보인다
 * @param style 바탕 모양
 * @param singleLine false면 [minLines] 줄 이상으로 늘어난다
 * @param leadingIcon 앞쪽 아이콘
 * @param trailing 뒤쪽에 붙일 내용(보기 토글, 단위 등)
 * @param visualTransformation 비밀번호는 PasswordVisualTransformation()을 넘긴다
 */
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    style: AppFieldStyle = AppFieldStyle.Outlined,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
    @DrawableRes leadingIcon: Int? = null,
    trailing: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    val colors = AppTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val shape = RoundedCornerShape(AppTheme.dimens.controlRadius)
    val borderColor = when {
        isError -> colors.error
        focused -> colors.borderFocus
        else -> colors.border
    }
    val background = when {
        !enabled -> colors.surfaceSoft
        style == AppFieldStyle.Filled -> colors.surfaceSoft
        else -> colors.surface
    }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (label != null) Text(label, style = AppTheme.typography.label, color = colors.textPrimary)
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            readOnly = readOnly,
            singleLine = singleLine,
            minLines = minLines,
            textStyle = AppTheme.typography.bodyStrong.copy(color = if (enabled) colors.textPrimary else colors.textSecondary),
            cursorBrush = SolidColor(colors.primary),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            visualTransformation = visualTransformation,
            interactionSource = interaction,
            decorationBox = { inner ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = AppTheme.dimens.fieldHeight)
                        .background(background, shape)
                        .border(1.dp, borderColor, shape)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (leadingIcon != null) AppIcon(leadingIcon, tint = colors.textSecondary, size = 20.dp)
                    Box(Modifier.weight(1f)) {
                        if (value.isEmpty() && placeholder != null) {
                            Text(placeholder, style = AppTheme.typography.body.copy(fontSize = AppTheme.typography.bodyStrong.fontSize), color = colors.textSecondary)
                        }
                        inner()
                    }
                    trailing?.invoke()
                }
            },
        )
        if (supportingText != null) {
            Text(
                supportingText,
                style = AppTheme.typography.caption,
                color = if (isError) colors.error else colors.textSecondary,
            )
        }
    }
}
