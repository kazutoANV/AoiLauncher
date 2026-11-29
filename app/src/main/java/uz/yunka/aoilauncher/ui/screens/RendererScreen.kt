package uz.yunka.aoilauncher.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.yunka.aoilauncher.ui.AppState

@Composable
fun RendererScreen(state: AppState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Ekran o'lchami", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    Text(text = "${state.resolutionScale}%", fontSize = 15.sp)
                }
                Text(
                    text = "Past qiymat unumdorlikni oshiradi, yuqori qiymat sifatni yaxshilaydi",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Slider(
                    value = state.resolutionScale.toFloat(),
                    onValueChange = { state.updateResolutionScale(it.toInt()) },
                    valueRange = 25f..100f
                )
            }
        }

        RendererSwitch("To'liq ekran", "Chetki kesiklarni e'tiborsiz qoldirib to'liq ekranda o'ynash", state.gameFullscreen) {
            state.updateGameFullscreen(it)
        }
        RendererSwitch("Barqaror unumdorlik", "Uzoq o'yinda qurilma qizib ketmasligi uchun", state.sustainedPerformance) {
            state.updateSustainedPerformance(it)
        }
        RendererSwitch("Eng yuqori yangilanish chastotasi", "Ekranning eng yuqori chastotasini so'rash", state.maxRefreshRate) {
            state.updateMaxRefreshRate(it)
        }
        RendererSwitch("Vulkan grafika API", "Minecraft 26.2+ uchun Vulkan, aks holda OpenGL", state.useVulkanGraphics) {
            state.updateUseVulkanGraphics(it)
        }
    }
}

@Composable
private fun RendererSwitch(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Text(text = subtitle, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = checked, onCheckedChange = onChange)
        }
    }
}
