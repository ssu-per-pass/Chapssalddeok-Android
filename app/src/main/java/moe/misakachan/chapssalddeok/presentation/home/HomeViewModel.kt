package moe.misakachan.chapssalddeok.presentation.home

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import moe.misakachan.chapssalddeok.domain.home.WelcomeRepository

data class HomeUiState(val welcomeMessage: String)

class HomeViewModel(repository: WelcomeRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState(repository.welcomeMessage()))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
}
