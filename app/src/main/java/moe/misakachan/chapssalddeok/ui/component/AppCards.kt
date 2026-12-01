package moe.misakachan.chapssalddeok.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

/** 카드 바탕. Default=흰 바탕, Highlight=옅은 주황, Featured=테두리가 있는 옅은 주황, Soft=옅은 회색. */
enum class AppCardStyle { Default, Highlight, Featured, Soft }

/**
 * 디자인의 카드. [onClick]이 있으면 눌러서 이동하는 카드가 된다.
 *
 * @param style 바탕 모양
 * @param padding 안쪽 여백(기본은 화면 종류별 카드 여백)
 * @param spacing 안쪽 항목 사이 간격
 */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    style: AppCardStyle = AppCardStyle.Default,
    padding: Dp = AppTheme.dimens.cardPadding,
    spacing: Dp = 8.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = AppTheme.colors
    val shape = RoundedCornerShape(AppTheme.dimens.cardRadius)
    val (background, border) = when (style) {
        AppCardStyle.Default -> colors.surface to colors.border
        AppCardStyle.Highlight -> colors.primarySoft to colors.primarySoft
        AppCardStyle.Featured -> colors.primaryTint to colors.border
        AppCardStyle.Soft -> colors.surfaceSoft to colors.surfaceSoft
    }
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(background, shape)
            .border(1.dp, border, shape)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(padding),
        verticalArrangement = Arrangement.spacedBy(spacing),
        content = content,
    )
}

/** 카드 머리글: 왼쪽 제목, 오른쪽에 배지나 '관리하기' 같은 동작. */
@Composable
fun AppCardHeader(title: String, modifier: Modifier = Modifier, trailing: (@Composable () -> Unit)? = null) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(title, modifier = Modifier.weight(1f).padding(end = 12.dp), style = AppTheme.typography.subtitle, color = AppTheme.colors.textPrimary)
        trailing?.invoke()
    }
}

/**
 * 안내 한 줄(옅은 바탕 + 아이콘). 예: '조용한 곳에서 태블릿을 고정하고 시작해주세요.'
 *
 * @param tone 색 조합(Neutral=회색 안내, Primary=주황 안내, Warning/Error 등)
 * @param icon 앞쪽 아이콘(없으면 글자만)
 */
@Composable
fun AppInfoBanner(
    text: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    tone: AppTone = AppTone.Neutral,
    @DrawableRes icon: Int? = null,
) {
    val content = if (tone == AppTone.Neutral) AppTheme.colors.textSecondary else tone.content()
    Row(
        modifier
            .fillMaxWidth()
            .background(tone.container(), RoundedCornerShape(AppTheme.dimens.controlRadius))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (icon != null) AppIcon(icon, tint = if (tone == AppTone.Neutral) AppTheme.colors.primary else content, size = 20.dp)
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (title != null) Text(title, style = AppTheme.typography.bodyStrong, color = if (tone == AppTone.Neutral) AppTheme.colors.textPrimary else content)
            Text(text, style = AppTheme.typography.bodySmall, color = content)
        }
    }
}

/**
 * 지표 카드(평균 답변 시간, 간투사 횟수 등).
 *
 * @param value 큰 숫자·시간
 * @param unit 값 옆 단위
 * @param delta 지난번과 비교한 글(예: '지난번보다 3회 감소')
 * @param deltaTone 변화의 좋고 나쁨 색(Success=좋아짐, Error=나빠짐, Neutral=변화 없음)
 * @param caption 맨 아래 기준 설명
 */
@Composable
fun AppMetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
    delta: String? = null,
    deltaTone: AppTone = AppTone.Success,
    caption: String? = null,
) {
    val colors = AppTheme.colors
    val shape = RoundedCornerShape(AppTheme.dimens.cardRadius - 4.dp)
    Column(
        modifier
            .background(colors.surface, shape)
            .border(1.dp, colors.border, shape)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(label, style = AppTheme.typography.bodySmall, color = colors.textSecondary)
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, style = AppTheme.typography.metricValue, color = colors.textPrimary)
            if (unit != null) Text(unit, Modifier.padding(bottom = 6.dp), style = AppTheme.typography.metricUnit, color = colors.textSecondary)
        }
        if (delta != null) {
            Text(delta, style = AppTheme.typography.caption, color = if (deltaTone == AppTone.Neutral) colors.textSecondary else deltaTone.content())
        }
        if (caption != null) Text(caption, style = AppTheme.typography.caption, color = colors.textSecondary)
    }
}

/** '잘한 점' / '보완할 점' 같은 색깔 있는 피드백 카드. [tone]으로 색을 고른다. */
@Composable
fun AppFeedbackCard(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    tone: AppTone = AppTone.Success,
) {
    Column(
        modifier
            .background(tone.container(), RoundedCornerShape(AppTheme.dimens.controlRadius))
            .padding(PaddingValues(20.dp)),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(title, style = AppTheme.typography.bodyStrong.copy(fontSize = AppTheme.typography.bodySmall.fontSize), color = tone.content())
        Text(body, style = AppTheme.typography.body, color = AppTheme.colors.textPrimary)
    }
}

/** 인용 상자(내 답변 전사 등): 작은 머리글과 본문. */
@Composable
fun AppQuoteBox(text: String, modifier: Modifier = Modifier, label: String? = null) {
    Column(
        modifier
            .fillMaxWidth()
            .background(AppTheme.colors.surfaceSoft, RoundedCornerShape(10.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (label != null) Text(label, style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
        Text(text, style = AppTheme.typography.bodySmall, color = AppTheme.colors.textPrimary)
    }
}
