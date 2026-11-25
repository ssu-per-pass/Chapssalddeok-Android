package moe.misakachan.chapssalddeok

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import moe.misakachan.chapssalddeok.presentation.navigation.AppNavHost
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { ChapssalddeokTheme { AppNavHost(initialFrame = if (BuildConfig.DEBUG) intent.getStringExtra("sample_frame") else null) } }
    }
}
