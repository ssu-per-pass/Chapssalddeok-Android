package moe.misakachan.chapssalddeok.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

/** 라디오 표시(원). 카드 안에서 선택 상태만 보여줄 때 쓴다. */
@Composable
fun AppRadioIndicator(selected: Boolean, modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    val ring = if (selected) colors.primary else colors.borderStrong
    Box(modifier.size(20.dp).border(1.5.dp, ring, CircleShape), contentAlignment = Alignment.Center) {
        if (selected) Box(Modifier.size(10.dp).background(colors.primary, CircleShape))
    }
}

/**
 * 선택 카드 하나(진행 모드, 진행 시간 같은 단일 선택).
 *
 * @param title 굵은 제목
 * @param description 제목 아래 설명
 * @param selected 선택 여부(선택되면 주황 테두리와 옅은 배경)
 */
@Composable
fun AppOptionCard(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    enabled: Boolean = true,
    compact: Boolean = false,
) {
    val colors = AppTheme.colors
    val shape = RoundedCornerShape(AppTheme.dimens.controlRadius)
    val cardModifier = modifier
        .clip(shape)
        .background(if (selected) colors.primarySoft else colors.surface, shape)
        .border(1.dp, if (selected) colors.primaryBorder else colors.border, shape)
        .selectable(selected = selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
        .padding(horizontal = if (compact) 8.dp else 16.dp, vertical = 16.dp)
    val labels: @Composable () -> Unit = {
        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp),
            horizontalAlignment = if (compact) Alignment.CenterHorizontally else Alignment.Start,
        ) {
            Text(
                title,
                style = AppTheme.typography.subtitle.copy(fontSize = AppTheme.typography.bodyStrong.fontSize * 1.15f),
                color = if (selected) colors.primary else colors.textPrimary,
                maxLines = if (compact) 1 else Int.MAX_VALUE,
                softWrap = !compact,
            )
            if (description != null) Text(description, style = AppTheme.typography.caption, color = colors.textSecondary)
        }
    }
    if (compact) {
        Column(cardModifier, horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AppRadioIndicator(selected)
            labels()
        }
    } else {
        Row(cardModifier, verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AppRadioIndicator(selected)
            labels()
        }
    }
}

@Immutable
data class AppOptionCardOption<T>(val value: T, val title: String, val description: String? = null)

/**
 * 선택 카드를 [columns]칸 격자로 늘어놓는다. 기본은 모두 한 줄(태블릿), 폰에서는 칸 수를 줄여서 넘긴다.
 */
@Composable
fun <T> AppOptionCardGroup(
    options: List<AppOptionCardOption<T>>,
    selected: T?,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    columns: Int = options.size.coerceAtLeast(1),
    enabled: Boolean = true,
    compact: Boolean = false,
) {
    val effectiveColumns = if (compact && androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.3f) 1 else columns.coerceAtLeast(1)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        options.chunked(effectiveColumns).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { option ->
                    AppOptionCard(
                        title = option.title,
                        description = option.description,
                        selected = option.value == selected,
                        onClick = { onSelected(option.value) },
                        enabled = enabled,
                        compact = compact,
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(effectiveColumns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** 켜짐/꺼짐 스위치(트랙 52×32). */
@Composable
fun AppSwitch(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val colors = AppTheme.colors
    val track by animateColorAsState(if (checked) colors.primary else colors.divider, label = "switchTrack")
    val thumbOffset by animateDpAsState(if (checked) 22.dp else 4.dp, label = "switchThumb")
    Box(
        modifier
            .size(width = 52.dp, height = 32.dp)
            .clip(CircleShape)
            .background(track)
            .then(
                if (onCheckedChange != null) {
                    Modifier.toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(Modifier.offset(x = thumbOffset).size(24.dp).background(colors.surface, CircleShape))
    }
}

/** 제목·설명과 스위치를 한 줄로(예: 꼬리질문으로 더 깊게 연습하기). */
@Composable
fun AppSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    enabled: Boolean = true,
) {
    Row(
        modifier
            .fillMaxWidth()
            .toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = AppTheme.typography.bodyStrong, color = AppTheme.colors.textPrimary)
            if (description != null) Text(description, style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
        }
        AppSwitch(checked, onCheckedChange = null, enabled = enabled)
    }
}

/** 체크박스(둥근 사각형). */
@Composable
fun AppCheckbox(checked: Boolean, modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    val shape = RoundedCornerShape(7.dp)
    Box(
        modifier
            .size(24.dp)
            .background(if (checked) colors.primary else colors.primarySoft, shape)
            .border(1.dp, if (checked) colors.primary else colors.primaryBorder, shape),
        contentAlignment = Alignment.Center,
    ) {
        if (checked) AppIcon(AppIcons.Check, tint = colors.textOnPrimary, size = 16.dp)
    }
}

/** 체크박스와 문구(동의 항목 등). */
@Composable
fun AppCheckboxRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    enabled: Boolean = true,
) {
    Row(
        modifier
            .fillMaxWidth()
            .toggleable(checked, enabled = enabled, role = Role.Checkbox, onValueChange = onCheckedChange),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AppCheckbox(checked)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(top = 2.dp)) {
            Text(label, style = AppTheme.typography.body, color = AppTheme.colors.textPrimary)
            if (description != null) Text(description, style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
        }
    }
}

@Immutable
data class AppTabOption<T>(val value: T, val label: String, val icon: Int? = null)

/** 알약 모양 탭(영상 면접 / 음성 면접). 고른 탭만 흰 바탕에 주황 글자로 보인다. */
@Composable
fun <T> AppSegmentedTabs(
    options: List<AppTabOption<T>>,
    selected: T,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    Row(
        modifier
            .fillMaxWidth()
            .background(colors.surfaceSoft, RoundedCornerShape(12.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEach { option ->
            val isSelected = option.value == selected
            val tint = if (isSelected) colors.primary else colors.textSecondary
            Row(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (isSelected) colors.surface else colors.surfaceSoft)
                    .selectable(selected = isSelected, role = Role.Tab) { onSelected(option.value) }
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (option.icon != null) AppIcon(option.icon, tint = tint, size = 18.dp)
                Text(option.label, style = AppTheme.typography.label, color = tint)
            }
        }
    }
}
