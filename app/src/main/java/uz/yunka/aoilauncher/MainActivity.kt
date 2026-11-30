package uz.yunka.aoilauncher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import android.view.KeyEvent
import android.view.MotionEvent
import uz.yunka.aoilauncher.game.GamepadInput
import uz.yunka.aoilauncher.ui.AppNavigation
import uz.yunka.aoilauncher.ui.AppState
import uz.yunka.aoilauncher.ui.SplashScreen
import uz.yunka.aoilauncher.ui.theme.AoiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val state = AppState(this)
        GamepadInput.isEnabled = { state.gamepadEnabled }
        setContent {
            AoiTheme(darkTheme = state.darkMode, palette = state.palette, customColor = state.customPrimary) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppRoot(state)
                }
            }
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean =
        GamepadInput.onKey(event) || super.dispatchKeyEvent(event)

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean =
        GamepadInput.onMotion(event) || super.dispatchGenericMotionEvent(event)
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
