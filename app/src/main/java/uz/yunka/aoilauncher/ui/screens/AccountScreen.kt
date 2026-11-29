package uz.yunka.aoilauncher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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

@Composable
fun AccountScreen(state: AppState, notify: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .padding(top = 12.dp)
                .size(96.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = state.playerName.take(1).uppercase(),
                fontSize = 36.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )
        }

        Text(text = state.playerName, fontSize = 18.sp, fontWeight = FontWeight.Medium)
        Text(
            text = "Offline akkaunt",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = state.playerName,
            onValueChange = { state.updateName(it) },
            label = { Text("O'yinchi nomi") },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { notify("Microsoft bilan kirish keyingi bosqichda ulanadi") },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text(text = "Microsoft bilan kirish", fontSize = 15.sp)
        }

        OutlinedButton(
            onClick = {
                state.updateName("Mehmon")
                notify("Akkauntdan chiqildi")
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text(text = "Akkauntdan chiqish", fontSize = 15.sp)
        }
    }
}
