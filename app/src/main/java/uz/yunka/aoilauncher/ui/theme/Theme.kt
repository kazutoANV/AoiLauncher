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

val Mint = Color(0xFF1D9E75)
val MintDark = Color(0xFF0F6E56)
val MintSoft = Color(0xFF9FE1CB)
val MintBg = Color(0xFFF3FBF8)
val Sakura = Color(0xFFF48FB8)
val SakuraSoft = Color(0xFFFDEBF4)
val Ink = Color(0xFF2E2640)

private val LightColors = lightColorScheme(
    primary = Mint,
    onPrimary = Color.White,
    primaryContainer = MintSoft,
    onPrimaryContainer = MintDark,
    secondary = Sakura,
    onSecondary = Color.White,
    secondaryContainer = SakuraSoft,
    onSecondaryContainer = Ink,
    background = MintBg,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Color(0xFFF0F7F4),
    onSurfaceVariant = Color(0xFF5B6B66)
)

private val DarkColors = darkColorScheme(
    primary = MintSoft,
    onPrimary = MintDark,
    primaryContainer = MintDark,
    onPrimaryContainer = MintSoft,
    secondary = Sakura,
    onSecondary = Ink,
    secondaryContainer = Color(0xFF4A2A3E),
    onSecondaryContainer = SakuraSoft,
    background = Ink,
    onBackground = Color(0xFFF5F0FA),
    surface = Color(0xFF332B45),
    onSurface = Color(0xFFF5F0FA),
    surfaceVariant = Color(0xFF3B3350),
    onSurfaceVariant = Color(0xFFCFC6DC)
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp)
)

@Composable
fun AoiTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        shapes = AppShapes,
        content = content
    )
}
