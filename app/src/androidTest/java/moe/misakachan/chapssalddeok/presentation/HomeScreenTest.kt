package moe.misakachan.chapssalddeok.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import moe.misakachan.chapssalddeok.presentation.home.HomeActions
import moe.misakachan.chapssalddeok.presentation.home.HomeResume
import moe.misakachan.chapssalddeok.presentation.home.HomeScreen
import moe.misakachan.chapssalddeok.presentation.home.HomeUiState
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** 상태를 직접 넘겨 [HomeScreen]만 검증한다. 서버·Firebase 없이 돈다. */
class HomeScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsWelcomeMessage() {
        composeRule.setContent {
            ChapssalddeokTheme(AppFormFactor.Phone) { HomeScreen(HomeUiState(userName = "테스터")) }
        }
        composeRule.onNodeWithText(HomeUiState.WELCOME_MESSAGE).assertIsDisplayed()
    }

    @Test
    fun showsRegisteredResumeFileName() {
        val state = HomeUiState(
            userName = "테스터",
            resume = HomeResume("내_이력서.pdf", "10.24 등록 · PDF", listOf("신입"), "이 이력서로 질문해요."),
        )
        composeRule.setContent { ChapssalddeokTheme(AppFormFactor.Phone) { HomeScreen(state) } }
        composeRule.onNodeWithText("내_이력서.pdf").assertIsDisplayed()
    }

    @Test
    fun errorStateShowsMessageAndRetryInvokesCallback() {
        var retried = false
        composeRule.setContent {
            ChapssalddeokTheme(AppFormFactor.Phone) {
                HomeScreen(
                    HomeUiState(userName = "테스터", error = "홈 정보를 불러오지 못했어요."),
                    HomeActions(onRetry = { retried = true }),
                )
            }
        }
        composeRule.onNodeWithText("홈 정보를 불러오지 못했어요.").assertIsDisplayed()
        composeRule.onNodeWithText("다시 시도").performClick()
        assertTrue(retried)
    }
}
