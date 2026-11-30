package uz.yunka.aoilauncher.ui.screens

import uz.yunka.aoilauncher.ui.theme.AoiButton

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.yunka.aoilauncher.ui.AppState

@Composable
fun ProfilesScreen(state: AppState, notify: (String) -> Unit) {
    var showNew by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newVersion by remember { mutableStateOf(state.selectedVersion) }
    var nameError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        state.profiles.forEachIndexed { i, profile ->
            val selected = i == state.selectedProfile
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        state.selectProfile(i)
                        notify("${profile.name} profili tanlandi")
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
                        Text(text = profile.name, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Text(
                            text = state.versionNames[profile.version],
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = {
                        if (state.profiles.size <= 1) {
                            notify("Oxirgi profilni o'chirib bo'lmaydi")
                        } else {
                            state.removeProfile(i)
                            notify("Profil o'chirildi")
                        }
                    }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "O'chirish")
                    }
                }
            }
        }

        AoiButton(
            onClick = {
                newName = ""
                newVersion = state.selectedVersion
                nameError = null
                showNew = true
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text(text = "Yangi profil", fontSize = 15.sp)
        }
    }

    if (showNew) {
        AlertDialog(
            onDismissRequest = { showNew = false },
            title = { Text("Yangi profil") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = {
                            newName = it
                            nameError = null
                        },
                        label = { Text("Profil nomi") },
                        singleLine = true,
                        isError = nameError != null,
                        supportingText = { nameError?.let { Text(it) } },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(text = "Versiya", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    state.versionNames.forEachIndexed { i, v ->
                        val sel = i == newVersion
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { newVersion = i },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (sel) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Text(text = v, fontSize = 14.sp, modifier = Modifier.padding(12.dp))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val err = state.addProfile(newName, newVersion)
                    if (err == null) {
                        showNew = false
                        notify("Profil yaratildi")
                    } else {
                        nameError = err
                    }
                }) { Text("Yaratish") }
            },
            dismissButton = {
                TextButton(onClick = { showNew = false }) { Text("Bekor qilish") }
            }
        )
    }
}
