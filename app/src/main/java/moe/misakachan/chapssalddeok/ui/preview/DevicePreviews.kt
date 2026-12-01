package moe.misakachan.chapssalddeok.ui.preview

import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import moe.misakachan.chapssalddeok.ui.component.layout.PhoneTopBar
import moe.misakachan.chapssalddeok.ui.theme.AppTheme

/** 태블릿 미리보기(1280×800dp, 가로). 폴더블을 펼친 크기와 같은 계열로 본다. */
const val TABLET_DEVICE = "spec:width=1280dp,height=800dp,dpi=240"

/** 폰 미리보기(393×852dp, 세로). */
const val PHONE_DEVICE = "spec:width=393dp,height=852dp,dpi=440"

private const val PAGE_BACKGROUND = 0xFFFEFCFA

/**
 * 화면 하나를 폰·태블릿으로 같이 보고 싶을 때(공통 컴포넌트, 개발용 화면) 붙이면 Tablet과 Phone 두 개가 함께 보인다.
 * 화면은 파일이 따로이므로 각각 [PreviewTablet], [PreviewPhone]을 쓴다.
 * 테마는 미리보기 기기의 너비로 폰/태블릿을 고르므로, 미리보기 함수는 `ChapssalddeokTheme { 화면 }`만 그리면 된다.
 */
@Preview(name = "Tablet", device = TABLET_DEVICE, showBackground = true, backgroundColor = PAGE_BACKGROUND)
@Preview(name = "Phone", device = PHONE_DEVICE, showBackground = true, backgroundColor = PAGE_BACKGROUND)
annotation class TabletPhonePreview

/** 태블릿 화면 파일의 미리보기에 붙인다. */
@Preview(name = "Tablet", device = TABLET_DEVICE, showBackground = true, backgroundColor = PAGE_BACKGROUND)
annotation class PreviewTablet

/** 폰 화면 파일의 미리보기에 붙인다. */
@Preview(name = "Phone", device = PHONE_DEVICE, showBackground = true, backgroundColor = PAGE_BACKGROUND)
annotation class PreviewPhone

/** NavHost 없이 개별 화면을 미리 볼 때 앱과 같은 공통 상단바를 표시한다. */
@Composable
fun PhonePreviewFrame(userName: String? = "건우", content: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize().background(AppTheme.colors.background).statusBarsPadding()) {
        PhoneTopBar(userName = userName, onSettings = {}, onProfile = {})
        Box(Modifier.weight(1f).fillMaxWidth()) { content() }
    }
}
