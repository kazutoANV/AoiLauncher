package uz.yunka.aoilauncher.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.yunka.aoilauncher.game.GamepadInput
import uz.yunka.aoilauncher.ui.AppState

@Composable
fun GamepadScreen(state: AppState) {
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
            Row(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Gamepad", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    Text(
                        text = "Gamepad boshqaruvini yoqish yoki o'chirish",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = state.gamepadEnabled, onCheckedChange = { state.updateGamepadEnabled(it) })
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Tekshiruv", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Text(text = "Bosilgan tugmalar: " + GamepadInput.pressedLabels(), fontSize = 13.sp)
                Text(
                    text = "Chap stick: " + "%.2f, %.2f".format(GamepadInput.leftStick.first, GamepadInput.leftStick.second),
                    fontSize = 13.sp
                )
                Text(
                    text = "O'ng stick: " + "%.2f, %.2f".format(GamepadInput.rightStick.first, GamepadInput.rightStick.second),
                    fontSize = 13.sp
                )
                Text(
                    text = "Triggerlar LT/RT: " + "%.2f, %.2f".format(GamepadInput.triggers.first, GamepadInput.triggers.second),
                    fontSize = 13.sp
                )
            }
        }
    }
}
