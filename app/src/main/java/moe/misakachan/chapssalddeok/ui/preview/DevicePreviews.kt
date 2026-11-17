package moe.misakachan.chapssalddeok.ui.preview

import androidx.compose.ui.tooling.preview.Preview

/** 태블릿 미리보기(1280×800dp, 가로). 폴더블을 펼친 크기와 같은 계열로 본다. */
const val TABLET_DEVICE = "spec:width=1280dp,height=800dp,dpi=240"

/** 폰 미리보기(393×852dp, 세로). */
const val PHONE_DEVICE = "spec:width=393dp,height=852dp,dpi=440"

private const val PAGE_BACKGROUND = 0xFFFEFCFA

/**
 * 화면 미리보기 하나에 붙이면 Android Studio에서 Tablet과 Phone 두 개가 함께 보인다.
 * 테마는 미리보기 기기의 너비로 폰/태블릿을 고르므로, 미리보기 함수는 `ChapssalddeokTheme { 화면 }`만 그리면 된다.
 */
@Preview(name = "Tablet", device = TABLET_DEVICE, showBackground = true, backgroundColor = PAGE_BACKGROUND)
@Preview(name = "Phone", device = PHONE_DEVICE, showBackground = true, backgroundColor = PAGE_BACKGROUND)
annotation class TabletPhonePreview
