package moe.misakachan.chapssalddeok.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.R
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

/** 드롭다운 항목. [value]는 선택 결과로 돌려주는 값이고, [title]/[subtitle]은 화면에 보이는 글자. */
@Immutable
data class AppDropdownOption<T>(
    val value: T,
    val title: String,
    val subtitle: String? = null,
    @DrawableRes val icon: Int? = null,
)

/**
 * 디자인의 드롭다운(예: 면접에 쓸 이력서 고르기).
 *
 * @param options 고를 수 있는 항목
 * @param selected 지금 고른 값(없으면 [placeholder]를 보인다)
 * @param onSelected 항목을 눌렀을 때
 * @param label 위쪽 라벨
 * @param placeholder 아직 고르지 않았을 때 보이는 글자
 * @param supportingText 아래 안내. [isError]이면 오류 색
 */
@Composable
fun <T> AppDropdown(
    options: List<AppDropdownOption<T>>,
    selected: T?,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = stringResource(R.string.dropdown_placeholder),
    supportingText: String? = null,
    enabled: Boolean = true,
    isError: Boolean = false,
) {
    val colors = AppTheme.colors
    val shape = RoundedCornerShape(AppTheme.dimens.controlRadius)
    var expanded by remember { mutableStateOf(false) }
    var triggerWidthPx by remember { mutableStateOf(0) }
    val current = options.firstOrNull { it.value == selected }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (label != null) Text(label, style = AppTheme.typography.label, color = colors.textPrimary)
        Box {
            Row(
                Modifier
                    .fillMaxWidth()
                    .onSizeChanged { triggerWidthPx = it.width }
                    .defaultMinSize(minHeight = AppTheme.dimens.fieldHeight)
                    .clip(shape)
                    .background(if (enabled) colors.surface else colors.surfaceSoft, shape)
                    .border(1.dp, if (isError) colors.error else if (expanded) colors.borderFocus else colors.border, shape)
                    .clickable(enabled = enabled, role = Role.DropdownList) { expanded = true }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (current != null) {
                    OptionContent(current, Modifier.weight(1f))
                } else {
                    Text(placeholder, Modifier.weight(1f), style = AppTheme.typography.bodyStrong, color = colors.textSecondary)
                }
                AppIcon(AppIcons.ChevronDown, tint = colors.textSecondary)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.width(with(LocalDensity.current) { triggerWidthPx.toDp() }),
                shape = shape,
                containerColor = colors.surface,
                tonalElevation = 0.dp,
                shadowElevation = 8.dp,
            ) {
                options.forEach { option ->
                    val isSelected = option.value == selected
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) colors.primarySoft else colors.surface)
                            .clickable(role = Role.Button) {
                                expanded = false
                                onSelected(option.value)
                            }
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                    ) { OptionContent(option, Modifier.fillMaxWidth(), emphasize = isSelected) }
                }
            }
        }
        if (supportingText != null) {
            Text(supportingText, style = AppTheme.typography.caption, color = if (isError) colors.error else colors.textSecondary)
        }
    }
}

@Composable
private fun <T> OptionContent(option: AppDropdownOption<T>, modifier: Modifier = Modifier, emphasize: Boolean = false) {
    val colors = AppTheme.colors
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        if (option.icon != null) {
            Box(
                Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(colors.primarySoft),
                contentAlignment = Alignment.Center,
            ) { AppIcon(option.icon, tint = colors.primary, size = 20.dp) }
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                option.title,
                style = AppTheme.typography.bodyStrong,
                color = if (emphasize) colors.primary else colors.textPrimary,
            )
            if (option.subtitle != null) {
                Text(option.subtitle, style = AppTheme.typography.caption, color = colors.textSecondary)
            }
        }
    }
}
