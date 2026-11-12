package moe.misakachan.chapssalddeok.presentation.home

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import moe.misakachan.chapssalddeok.ui.component.ChapssalddeokText
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeRoute(viewModel: HomeViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(state)
}

@Composable
fun HomeScreen(state: HomeUiState) {
    Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
        ChapssalddeokText(text = state.welcomeMessage, modifier = Modifier.padding(padding))
    }
}
