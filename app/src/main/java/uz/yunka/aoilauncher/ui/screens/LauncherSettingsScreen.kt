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
fun LauncherSettingsScreen(state: AppState) {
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
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = "Bosh sahifa ko'rinishi", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                listOf("Yon karta", "Markaz").forEachIndexed { i, name ->
                    val sel = i == state.homeLayout
                    Card(
                        onClick = { state.updateHomeLayout(i) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (sel) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.background
                        )
                    ) {
                        Text(text = name, fontSize = 14.sp, modifier = Modifier.padding(14.dp))
                    }
                }
            }
        }

        SliderCard(
            "Animatsiya tezligi",
            "Sahifa va tugma animatsiyalari tezligini sozlash",
            "×" + String.format("%.1f", state.animationSpeed),
            state.animationSpeed,
            0.5f..2f
        ) { state.updateAnimationSpeed(it) }

        SwitchCard("Sahifa animatsiyasi", "Sahifalar almashganda animatsiya o'ynaydi", state.pageTransition) {
            state.updatePageTransition(it)
        }

        SliderCard(
            "Fon xiraligi",
            "Fon rasmi uchun xiralik. Ko'p unumdorlik sarflaydi",
            "${state.blurDp} dp",
            state.blurDp.toFloat(),
            0f..24f
        ) { state.updateBlurDp(it.toInt()) }

        SliderCard(
            "Fon shaffofligi",
            "Fon ustidagi elementlar shaffofligi",
            "${state.backgroundOpacity}%",
            state.backgroundOpacity.toFloat(),
            0f..100f
        ) { state.updateBackgroundOpacity(it.toInt()) }

        SliderCard(
            "Log saqlash muddati",
            "Shundan eski loglar avtomatik o'chiriladi",
            "${state.logRetentionDays} kun",
            state.logRetentionDays.toFloat(),
            1f..30f
        ) { state.updateLogRetentionDays(it.toInt()) }

        SwitchCard("To'liq ekran", "Chetki kesiklarni e'tiborsiz qoldirish", state.uiFullscreen) {
            state.updateUiFullscreen(it)
        }

        SwitchCard("Bayram effektlari", "Ma'lum kunlarda maxsus effektlar", state.easterEggs) {
            state.updateEasterEggs(it)
        }
    }
}

@Composable
private fun SliderCard(
    title: String,
    subtitle: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Text(text = valueText, fontSize = 15.sp)
            }
            Text(text = subtitle, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Slider(value = value, onValueChange = onChange, valueRange = range)
        }
    }
}

@Composable
private fun SwitchCard(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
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
