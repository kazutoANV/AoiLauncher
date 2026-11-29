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
fun SettingsScreen(state: AppState, notify: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Sozlamalar",
            fontSize = 22.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground
        )

        SettingCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Xotira (RAM)", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Text(text = "${state.ramGb.toInt()} GB", fontSize = 15.sp)
            }
            Slider(
                value = state.ramGb,
                onValueChange = { state.updateRam(it) },
                valueRange = 2f..8f,
                steps = 5
            )
        }

        SettingCard {
            SwitchRow(
                title = "Qorong'i rejim",
                subtitle = "Ilova ko'rinishi",
                checked = state.darkMode,
                onChange = { state.updateDark(it) }
            )
        }

        SettingCard {
            SwitchRow(
                title = "Tebranish",
                subtitle = "Tugmalar bosilganda",
                checked = state.vibrate,
                onChange = { state.updateVibrateEnabled(it) }
            )
        }

        SettingCard {
            SwitchRow(
                title = "Avto-yangilash",
                subtitle = "Modlarni fonda yangilash",
                checked = state.autoUpdate,
                onChange = {
                    state.updateAutoUpdateEnabled(it)
                    notify(if (it) "Avto-yangilash yoqildi" else "Avto-yangilash o'chirildi")
                }
            )
        }
    }
}

@Composable
private fun SettingCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(
                text = subtitle,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
