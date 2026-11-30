package uz.yunka.aoilauncher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.yunka.aoilauncher.ui.AppState
import uz.yunka.aoilauncher.ui.theme.paletteColor
import uz.yunka.aoilauncher.ui.theme.paletteNames

private fun argb(r: Int, g: Int, b: Int): Int = (0xFF shl 24) or (r shl 16) or (g shl 8) or b

private val quickColors = listOf(
    0xFF1D9E75, 0xFFE0609A, 0xFF2F7FC1, 0xFF7C4DFF,
    0xFFE53935, 0xFFFB8C00, 0xFFFDD835, 0xFF43A047
).map { it.toInt() }

@Composable
fun ThemesScreen(state: AppState) {
    val c = state.customPrimary
    val r = (c shr 16) and 0xFF
    val g = (c shr 8) and 0xFF
    val b = c and 0xFF

    fun setRgb(nr: Int, ng: Int, nb: Int) {
        state.updateCustomColor(argb(nr, ng, nb))
        state.updatePalette(3)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Mavzuni tanlang",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        paletteNames.forEachIndexed { i, name ->
            val selected = i == state.palette
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { state.updatePalette(i) },
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                        .then(if (selected) Modifier.border(2.dp, paletteColor(i, c), RoundedCornerShape(22.dp)) else Modifier),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(paletteColor(i, c))
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(text = name, fontSize = 15.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                    if (selected) {
                        Icon(Icons.Rounded.Check, contentDescription = "Tanlangan", tint = paletteColor(i, c))
                    }
                }
            }
        }

        Text(
            text = "Maxsus mavzu",
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color(c))
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        text = "#%02X%02X%02X".format(r, g, b),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Text(text = "Qizil: $r", fontSize = 13.sp)
                Slider(value = r.toFloat(), onValueChange = { setRgb(it.toInt(), g, b) }, valueRange = 0f..255f)
                Text(text = "Yashil: $g", fontSize = 13.sp)
                Slider(value = g.toFloat(), onValueChange = { setRgb(r, it.toInt(), b) }, valueRange = 0f..255f)
                Text(text = "Ko'k: $b", fontSize = 13.sp)
                Slider(value = b.toFloat(), onValueChange = { setRgb(r, g, it.toInt()) }, valueRange = 0f..255f)

                Text(text = "Tezkor ranglar", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    quickColors.forEach { q ->
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(q))
                                .clickable {
                                    state.updateCustomColor(q)
                                    state.updatePalette(3)
                                }
                        )
                    }
                }
            }
        }
    }
}
