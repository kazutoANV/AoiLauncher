package uz.yunka.aoilauncher.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * Element paydo bo'lish animatsiyasi: yumshoq fade + pastdan ko'tarilish.
 * index bo'yicha ketma-ket (stagger) chiqadi.
 */
@Composable
fun Modifier.entrance(index: Int = 0, stepMs: Long = 55L): Modifier {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(index * stepMs)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
        )
    }
    return this.graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * 28.dp.toPx()
    }
}

/** Ekranlar orasidagi premium o'tish parametrlari. */
const val PREMIUM_SCALE_IN = 0.97f
