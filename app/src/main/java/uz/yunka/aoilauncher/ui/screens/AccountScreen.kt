package uz.yunka.aoilauncher.ui.screens

import uz.yunka.aoilauncher.ui.theme.AoiButton

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
    var showChooser by remember { mutableStateOf(false) }
    var showOffline by remember { mutableStateOf(false) }
    var offlineName by remember { mutableStateOf("") }
    var offlineError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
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

        state.accounts.forEachIndexed { i, account ->
            val selected = i == state.selectedAccount
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        state.selectAccount(i)
                        notify("${account.name} tanlandi")
                    },
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surface
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (selected) Icons.Rounded.RadioButtonChecked else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = account.name, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Text(
                            text = if (account.type == "Offline") "Offline akkaunt" else account.type,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = {
                        if (state.accounts.size <= 1) {
                            notify("Oxirgi akkauntni o'chirib bo'lmaydi")
                        } else {
                            state.removeAccount(i)
                            notify("Akkaunt o'chirildi")
                        }
                    }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "O'chirish")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        AoiButton(
            onClick = { showChooser = true },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text(text = "Akkaunt qo'shish", fontSize = 15.sp)
        }
    }

    if (showChooser) {
        AlertDialog(
            onDismissRequest = { showChooser = false },
            title = { Text("Akkaunt turi") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AoiButton(
                        onClick = {
                            showChooser = false
                            notify("Microsoft kirish keyingi bosqichda ulanadi")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Microsoft") }
                    AoiButton(
                        onClick = {
                            showChooser = false
                            notify("Auth server keyingi bosqichda ulanadi")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Auth server") }
                    AoiButton(
                        onClick = {
                            showChooser = false
                            showOffline = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Offline") }
                }
            },
            confirmButton = {
                TextButton(onClick = { showChooser = false }) { Text("Yopish") }
            }
        )
    }

    if (showOffline) {
        AlertDialog(
            onDismissRequest = { showOffline = false },
            title = { Text("Offline akkaunt") },
            text = {
                OutlinedTextField(
                    value = offlineName,
                    onValueChange = {
                        offlineName = it
                        offlineError = null
                    },
                    label = { Text("O'yinchi nomi") },
                    singleLine = true,
                    isError = offlineError != null,
                    supportingText = { offlineError?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val err = state.addOfflineAccount(offlineName)
                    if (err == null) {
                        showOffline = false
                        notify("Akkaunt qo'shildi")
                        offlineName = ""
                    } else {
                        offlineError = err
                    }
                }) { Text("Tasdiqlash") }
            },
            dismissButton = {
                TextButton(onClick = { showOffline = false }) { Text("Bekor qilish") }
            }
        )
    }
}
