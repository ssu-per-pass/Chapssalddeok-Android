package moe.misakachan.chapssalddeok.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.R
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

/**
 * 페이지 맨 위 머리글(작은 영문 라벨 + 큰 제목 + 설명). 오른쪽 끝에 [trailing]으로 배지나 버튼을 둘 수 있다.
 *
 * @param eyebrow 제목 위 주황색 작은 라벨(예: 'INTERVIEW SETUP')
 */
@Composable
fun AppPageHeader(
    title: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (eyebrow != null) Text(eyebrow, style = AppTheme.typography.eyebrow, color = AppTheme.colors.primary)
            Text(title, style = AppTheme.typography.headline, color = AppTheme.colors.textPrimary)
            if (subtitle != null) Text(subtitle, style = AppTheme.typography.body, color = AppTheme.colors.textSecondary)
        }
        trailing?.invoke()
    }
}

/** 섹션 제목 한 줄(예: '진행 모드'). */
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, style = AppTheme.typography.label, color = AppTheme.colors.textPrimary, modifier = modifier.padding(top = 8.dp))
}

@Composable
fun BodyText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = AppTheme.colors.textBody,
    textAlign: TextAlign? = null,
) {
    Text(text, style = AppTheme.typography.body, color = color, textAlign = textAlign, modifier = modifier)
}

/** 라벨과 값을 한 줄에 보여주는 지표 행. */
@Composable
fun MetricRow(label: String, value: String, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = AppTheme.typography.body, color = AppTheme.colors.textSecondary)
        Text(value, style = AppTheme.typography.bodyStrong, color = AppTheme.colors.textPrimary)
    }
}

/**
 * 판정 표시. 찹쌀떡(합격)은 웃는 마스코트, 미역국(불합격)은 시무룩한 미역국 그림과 함께 보인다.
 *
 * @param showArt false면 글자만 보인다
 */
@Composable
fun VerdictBadge(pass: Boolean, modifier: Modifier = Modifier, showArt: Boolean = true) {
    val colors = AppTheme.colors
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        if (showArt) {
            AppIllustration(if (pass) VerdictArt.PassSmile.image else VerdictArt.Fail.image, Modifier.size(72.dp))
        }
        Text(
            stringResource(if (pass) R.string.verdict_pass else R.string.verdict_fail),
            style = AppTheme.typography.headline,
            color = if (pass) colors.primary else colors.error,
        )
    }
}

/**
 * 비어 있음·오류 안내. 마스코트와 한두 줄 문구, 필요하면 버튼([action])을 보인다.
 *
 * @param face 보여줄 마스코트 표정(기본은 시무룩)
 */
@Composable
fun EmptyState(
    message: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    face: MascotFace = MascotFace.Worried,
    action: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier.fillMaxWidth().padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        AppMascot(face, width = 96.dp)
        if (title != null) Text(title, style = AppTheme.typography.subtitle, color = AppTheme.colors.textPrimary, textAlign = TextAlign.Center)
        Text(message, style = AppTheme.typography.body, color = AppTheme.colors.textSecondary, textAlign = TextAlign.Center)
        action?.invoke()
    }
}
