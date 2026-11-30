package uz.yunka.aoilauncher.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp

val paletteNames = listOf("Yashil", "Sakura", "Okean", "Maxsus")

fun paletteColor(index: Int, custom: Int): Color = when (index) {
    1 -> Color(0xFFE0609A)
    2 -> Color(0xFF2F7FC1)
    3 -> Color(custom)
    else -> Color(0xFF1D9E75)
}

private val Sakura = Color(0xFFF48FB8)
private val Ink = Color(0xFF2E2640)
private val MintBg = Color(0xFFF3FBF8)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp)
)

@Composable
fun AoiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    palette: Int = 0,
    customColor: Int = 0xFF7C4DFF.toInt(),
    content: @Composable () -> Unit
) {
    val base = paletteColor(palette, customColor)
    val white = Color.White
    val black = Color.Black

    val colors = if (darkTheme) {
        darkColorScheme(
            primary = lerp(base, white, 0.45f),
            onPrimary = lerp(base, black, 0.85f),
            primaryContainer = lerp(base, black, 0.55f),
            onPrimaryContainer = lerp(base, white, 0.8f),
            secondary = Sakura,
            onSecondary = Ink,
            background = Ink,
            onBackground = Color(0xFFF5F0FA),
            surface = Color(0xFF332B45),
            onSurface = Color(0xFFF5F0FA),
            surfaceVariant = Color(0xFF3B3350),
            onSurfaceVariant = Color(0xFFCFC6DC)
        )
    } else {
        lightColorScheme(
            primary = base,
            onPrimary = white,
            primaryContainer = lerp(base, white, 0.75f),
            onPrimaryContainer = lerp(base, black, 0.55f),
            secondary = Sakura,
            onSecondary = white,
            secondaryContainer = Color(0xFFFDEBF4),
            onSecondaryContainer = Ink,
            background = MintBg,
            onBackground = Ink,
            surface = white,
            onSurface = Ink,
            surfaceVariant = Color(0xFFF0F7F4),
            onSurfaceVariant = Color(0xFF5B6B66)
        )
    }

    MaterialTheme(colorScheme = colors, shapes = AppShapes, content = content)
}
