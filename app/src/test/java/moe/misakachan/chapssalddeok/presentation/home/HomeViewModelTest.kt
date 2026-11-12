package moe.misakachan.chapssalddeok.presentation.home

import moe.misakachan.chapssalddeok.domain.home.WelcomeRepository
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeViewModelTest {
    @Test
    fun exposesContentFromRepository() {
        val repository = object : WelcomeRepository {
            override fun welcomeMessage() = "Welcome"
        }
        assertEquals("Welcome", HomeViewModel(repository).uiState.value.welcomeMessage)
    }
}
