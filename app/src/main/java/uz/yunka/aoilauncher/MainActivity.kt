package uz.yunka.aoilauncher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import uz.yunka.aoilauncher.ui.AppNavigation
import uz.yunka.aoilauncher.ui.AppState
import uz.yunka.aoilauncher.ui.SplashScreen
import uz.yunka.aoilauncher.ui.theme.AoiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val state = AppState(this)
        setContent {
            AoiTheme(darkTheme = state.darkMode, palette = state.palette) {
                AppRoot(state)
            }
        }
    }
}

@Composable
fun AppRoot(state: AppState) {
    var showSplash by remember { mutableStateOf(true) }

    if (showSplash) {
        SplashScreen(onFinished = { showSplash = false })
    } else {
        AppNavigation(state)
    }
}
