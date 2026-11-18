package moe.misakachan.chapssalddeok.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

/**
 * 면접 화면 맨 위 줄. 왼쪽에 모드·직무와 질문 진행, 오른쪽에 경과 시간과 종료 버튼.
 *
 * @param title 예: '연습 모드 · 안드로이드 개발'
 * @param subtitle 예: '기본 질문 02 / 05'
 * @param timerText 경과 시간. null이면 시간 표시를 숨긴다(실전 모드)
 * @param onExit null이면 종료 버튼을 숨긴다
 */
@Composable
fun AppInterviewTopBar(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    timerText: String? = null,
    timerLabel: String = "면접 진행 시간",
    exitLabel: String = "면접 종료",
    onExit: (() -> Unit)? = null,
) {
    val colors = AppTheme.colors
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(Modifier.size(40.dp).background(colors.primary, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
            AppIcon(AppIcons.Mic, tint = colors.textOnPrimary, size = 22.dp)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = AppTheme.typography.bodyStrong.copy(fontSize = AppTheme.typography.button.fontSize), color = colors.textPrimary)
            Text(subtitle, style = AppTheme.typography.bodySmall, color = colors.textSecondary)
        }
        if (timerText != null) {
            Column(horizontalAlignment = Alignment.End) {
                if (AppTheme.formFactor == AppFormFactor.Tablet) Text(timerLabel, style = AppTheme.typography.caption, color = colors.textSecondary)
                Text(timerText, style = AppTheme.typography.timer, color = colors.textSecondary)
            }
        }
        if (onExit != null) AppButton(exitLabel, onExit, variant = AppButtonVariant.Text, size = AppButtonSize.Small, fullWidth = false)
    }
}

/**
 * 면접 질문 무대: 말하는 사람 표시, 질문 분류, 큰 질문 글, 보조 설명, 아래쪽 표시 영역.
 *
 * @param speaker 예: 'AI 면접관이 질문하고 있어요'
 * @param category 질문 분류(주황 글자, 예: '프로젝트 경험')
 * @param hint 질문 아래 작은 설명
 * @param indicator 맨 아래 표시(파형·점 진행 등)
 */
@Composable
fun AppQuestionStage(
    question: String,
    modifier: Modifier = Modifier,
    speaker: String? = null,
    category: String? = null,
    hint: String? = null,
    indicator: (@Composable () -> Unit)? = null,
) {
    val colors = AppTheme.colors
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (speaker != null) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.size(36.dp).background(colors.primarySoft, RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                    AppIcon(AppIcons.Mic, tint = colors.primary, size = 20.dp)
                }
                Text(speaker, style = AppTheme.typography.body, color = colors.textSecondary)
            }
        }
        if (category != null) Text(category, style = AppTheme.typography.label, color = colors.primary)
        val questionStyle = if (AppTheme.formFactor == AppFormFactor.Phone) {
            AppTheme.typography.question.copy(lineBreak = LineBreak.Heading)
        } else {
            AppTheme.typography.question
        }
        Text(question, modifier = Modifier.widthIn(max = 704.dp), style = questionStyle, color = colors.textPrimary, textAlign = TextAlign.Center)
        if (hint != null) Text(hint, style = AppTheme.typography.bodySmall, color = colors.textSecondary, textAlign = TextAlign.Center)
        if (indicator != null) {
            Spacer(Modifier.size(4.dp))
            indicator()
        }
    }
}

/**
 * 내 카메라 미리보기 틀. 카메라가 붙으면 [content]에 실제 미리보기를 넣고, 없으면 사람 모양 자리표시를 보인다.
 *
 * @param label 위 글자(예: '내 화면')
 * @param status 아래 글자(예: '카메라 켜짐')
 * @param guide true면 얼굴 위치 안내 점선을 겹친다
 * @param message 미리보기 위에 얹는 안내 문구
 */
@Composable
fun AppCameraPreview(
    modifier: Modifier = Modifier,
    label: String? = null,
    status: String? = null,
    guide: Boolean = false,
    message: String? = null,
    content: (@Composable BoxScope.() -> Unit)? = null,
) {
    val colors = AppTheme.colors
    val shape = RoundedCornerShape(16.dp)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (label != null) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                AppIcon(AppIcons.Camera, tint = colors.textSecondary, size = 16.dp)
                Text(label, style = AppTheme.typography.caption, color = colors.textSecondary)
            }
        }
        Box(
            Modifier.fillMaxWidth().aspectRatio(416f / 190f).clip(shape).background(colors.cameraBackground, shape),
            contentAlignment = Alignment.BottomCenter,
        ) {
            if (content != null) {
                content()
            } else {
                Silhouette(Modifier.fillMaxSize())
            }
            if (guide) {
                Box(
                    Modifier
                        .align(Alignment.Center)
                        .size(width = 96.dp, height = 120.dp)
                        .dashedBorder(colors.primaryBorder, 48.dp),
                )
            }
            if (message != null) {
                Text(
                    message,
                    Modifier.padding(bottom = 12.dp),
                    style = AppTheme.typography.caption,
                    color = colors.textOnPrimary,
                    textAlign = TextAlign.Center,
                )
            }
        }
        if (status != null) Text(status, style = AppTheme.typography.caption, color = colors.textSecondary)
    }
}

/** 카메라 자리표시용 사람 모양(머리 + 어깨). */
@Composable
private fun Silhouette(modifier: Modifier = Modifier) {
    val figure = AppTheme.colors.cameraFigure
    Box(modifier, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(44.dp).background(figure, CircleShape))
            Spacer(Modifier.size(6.dp))
            Box(Modifier.size(width = 104.dp, height = 56.dp).background(figure, RoundedCornerShape(topStart = 52.dp, topEnd = 52.dp)))
        }
    }
}

/**
 * 면접 화면 아래 조작 줄: 왼쪽에 현재 상태, 오른쪽에 보조·주 버튼.
 *
 * @param recording true면 상태 제목을 빨간색(녹음 중)으로 보인다
 * @param secondaryLabel 보조 버튼 글자(없으면 숨김). 글자만 있는 버튼으로 보인다
 * @param primaryLabel 주 버튼 글자(없으면 숨김)
 * @param primaryEnabled false면 주 버튼이 눌리지 않고 옅은 모양이 된다(예: '질문 재생 중')
 */
@Composable
fun AppInterviewControlBar(
    statusTitle: String,
    modifier: Modifier = Modifier,
    statusDescription: String? = null,
    recording: Boolean = false,
    secondaryLabel: String? = null,
    onSecondary: () -> Unit = {},
    primaryLabel: String? = null,
    onPrimary: () -> Unit = {},
    primaryEnabled: Boolean = true,
    primaryVariant: AppButtonVariant = AppButtonVariant.Primary,
) {
    val colors = AppTheme.colors
    val compact = AppTheme.formFactor == AppFormFactor.Phone
    val shape = RoundedCornerShape(AppTheme.dimens.cardRadius)
    val status: @Composable (Modifier) -> Unit = { m ->
        Row(m, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(Modifier.size(48.dp).background(colors.primarySoft, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                AppIcon(AppIcons.Mic, tint = if (recording) colors.error else colors.primary, size = 22.dp)
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(statusTitle, style = AppTheme.typography.bodyStrong.copy(fontSize = AppTheme.typography.button.fontSize), color = if (recording) colors.error else colors.textPrimary)
                if (statusDescription != null) Text(statusDescription, style = AppTheme.typography.bodySmall, color = colors.textSecondary)
            }
        }
    }
    val actions: @Composable (Modifier) -> Unit = { m ->
        Row(
            m,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp, if (compact) Alignment.Start else Alignment.End),
        ) {
            if (secondaryLabel != null) {
                AppButton(secondaryLabel, onSecondary, variant = AppButtonVariant.Text, fullWidth = false)
            }
            if (primaryLabel != null) {
                AppButton(
                    primaryLabel, onPrimary,
                    if (compact) Modifier.weight(1f) else Modifier.widthIn(min = 240.dp),
                    variant = if (primaryEnabled) primaryVariant else AppButtonVariant.Soft,
                    enabled = primaryEnabled,
                    fullWidth = compact,
                )
            }
        }
    }
    Column(
        modifier
            .fillMaxWidth()
            .background(colors.surface, shape)
            .border(1.dp, colors.border, shape)
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (compact) {
            status(Modifier.fillMaxWidth())
            actions(Modifier.fillMaxWidth())
        } else {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                status(Modifier.weight(1f))
                actions(Modifier.weight(1f))
            }
        }
    }
}
