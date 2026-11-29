package uz.yunka.aoilauncher.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val paletteNames = listOf("Yashil", "Sakura", "Okean")

fun paletteColor(index: Int): Color = when (index) {
    1 -> Color(0xFFE0609A)
    2 -> Color(0xFF2F7FC1)
    else -> Color(0xFF1D9E75)
}

private fun containerColor(index: Int): Color = when (index) {
    1 -> Color(0xFFFDE1EE)
    2 -> Color(0xFFD6EAFB)
    else -> Color(0xFF9FE1CB)
}

private fun onContainerColor(index: Int): Color = when (index) {
    1 -> Color(0xFF7A1F4B)
    2 -> Color(0xFF0D3E63)
    else -> Color(0xFF0F6E56)
}

private fun darkPrimary(index: Int): Color = when (index) {
    1 -> Color(0xFFF7A8CC)
    2 -> Color(0xFF8FC4EE)
    else -> Color(0xFF9FE1CB)
}

private fun darkContainer(index: Int): Color = when (index) {
    1 -> Color(0xFF6B2D52)
    2 -> Color(0xFF1E4F78)
    else -> Color(0xFF0F6E56)
}

private fun darkOnContainer(index: Int): Color = when (index) {
    1 -> Color(0xFFFDE1EE)
    2 -> Color(0xFFD6EAFB)
    else -> Color(0xFF9FE1CB)
}

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp)
)

@Composable
fun AoiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    palette: Int = 0,
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) {
        darkColorScheme(
            primary = darkPrimary(palette),
            onPrimary = Color(0xFF0B2E22),
            primaryContainer = darkContainer(palette),
            onPrimaryContainer = darkOnContainer(palette),
            secondary = Color(0xFFF48FB8),
            onSecondary = Color(0xFF2E2640),
            background = Color(0xFF2E2640),
            onBackground = Color(0xFFF5F0FA),
            surface = Color(0xFF332B45),
            onSurface = Color(0xFFF5F0FA),
            surfaceVariant = Color(0xFF3B3350),
            onSurfaceVariant = Color(0xFFCFC6DC)
        )
    } else {
        lightColorScheme(
            primary = paletteColor(palette),
            onPrimary = Color.White,
            primaryContainer = containerColor(palette),
            onPrimaryContainer = onContainerColor(palette),
            secondary = Color(0xFFF48FB8),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFFDEBF4),
            onSecondaryContainer = Color(0xFF2E2640),
            background = Color(0xFFF3FBF8),
            onBackground = Color(0xFF2E2640),
            surface = Color.White,
            onSurface = Color(0xFF2E2640),
            surfaceVariant = Color(0xFFF0F7F4),
            onSurfaceVariant = Color(0xFF5B6B66)
        )
    }

    MaterialTheme(
        colorScheme = colors,
        shapes = AppShapes,
        content = content
    )
}
