package uz.yunka.aoilauncher.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val PaleBg = Color(0xFFFFF7FB)
private val TileBg = Color(0xFFF3FBF8)
private val PillMint = Color(0xFF9FE1CB)
private val CubeTop = Color(0xFF1D9E75)
private val CubeLeft = Color(0xFF0F6E56)
private val CubeRight = Color(0xFF5DCAA5)

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var visible by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.6f,
        animationSpec = tween(durationMillis = 800),
        label = "logoScale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 800),
        label = "logoAlpha"
    )

    LaunchedEffect(Unit) {
        visible = true
        delay(2000)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(PaleBg, Color(0xFFFCE4F0)))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Canvas(
                modifier = Modifier
                    .size(140.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        this.alpha = alpha
                    }
            ) {
                drawCubeLogo()
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Aoi Launcher",
                fontSize = 24.sp,
                color = Color(0xFF3A2A4A),
                modifier = Modifier.graphicsLayer { this.alpha = alpha }
            )
        }
    }
}

private fun DrawScope.drawCubeLogo() {
    val s = size.width / 120f

    fun p(x: Float, y: Float) = Offset(x * s, y * s)

    fun face(points: List<Offset>, color: Color) {
        val path = Path().apply {
            moveTo(points[0].x, points[0].y)
            for (i in 1 until points.size) lineTo(points[i].x, points[i].y)
            close()
        }
        drawPath(path, color)
        drawPath(path, color, style = Stroke(width = 8f * s, join = StrokeJoin.Round))
    }

    drawRoundRect(
        color = TileBg,
        size = size,
        cornerRadius = CornerRadius(32f * s)
    )

    drawRoundRect(
        color = PillMint,
        topLeft = p(14f, 44f),
        size = Size(92f * s, 32f * s),
        cornerRadius = CornerRadius(16f * s)
    )

    withTransform({
        rotate(degrees = -18f, pivot = p(60f, 60f))
    }) {
        face(listOf(p(60f, 36f), p(80f, 48f), p(60f, 60f), p(40f, 48f)), CubeTop)
        face(listOf(p(40f, 48f), p(60f, 60f), p(60f, 82f), p(40f, 70f)), CubeLeft)
        face(listOf(p(60f, 60f), p(80f, 48f), p(80f, 70f), p(60f, 82f)), CubeRight)
    }
}
