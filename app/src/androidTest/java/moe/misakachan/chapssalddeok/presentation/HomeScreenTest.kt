package moe.misakachan.chapssalddeok.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import moe.misakachan.chapssalddeok.MainActivity
import moe.misakachan.chapssalddeok.R
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun displaysInjectedWelcomeMessage() {
        val message = composeRule.activity.getString(R.string.home_welcome)
        composeRule.onNodeWithText(message).assertIsDisplayed()
    }
}
