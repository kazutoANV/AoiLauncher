package uz.yunka.aoilauncher.ui.screens

import uz.yunka.aoilauncher.ui.theme.AoiButton

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import uz.yunka.aoilauncher.game.LocalMod
import uz.yunka.aoilauncher.game.ModHit
import uz.yunka.aoilauncher.game.ModManager
import uz.yunka.aoilauncher.ui.AppState

private val loaders = listOf("fabric", "forge", "neoforge", "quilt")

@Composable
fun ModsScreen(state: AppState, notify: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    val dir = ModManager.modsDir(state.storageRoot, state.mcVersion)
    var refresh by remember { mutableStateOf(0) }
    val local = remember(dir.absolutePath, refresh) { ModManager.list(dir) }

    var query by remember { mutableStateOf("") }
    var loader by remember { mutableStateOf("fabric") }
    var hits by remember { mutableStateOf<List<ModHit>>(emptyList()) }
    var busy by remember { mutableStateOf<String?>(null) }
    var searching by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "Mahalliy modlar · ${state.mcVersion}",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        }

        if (local.isEmpty()) {
            item {
                Text(
                    text = "Hali mod yo'q. Quyida qidirib yuklang.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(local, key = { it.file.absolutePath }) { m: LocalMod ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = m.displayName, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Text(
                            text = if (m.enabled) "Yoqilgan" else "O'chirilgan",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = m.enabled,
                        onCheckedChange = {
                            ModManager.toggle(m)
                            refresh++
                        }
                    )
                    IconButton(onClick = {
                        ModManager.delete(m)
                        refresh++
                        notify("Mod o'chirildi")
                    }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "O'chirish")
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Modrinth'dan qidirish", fontSize = 15.sp, fontWeight = FontWeight.Medium)
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Mod nomi") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                loaders.forEach { l ->
                    if (l == loader) {
                        AoiButton(onClick = { loader = l }, shape = RoundedCornerShape(14.dp)) {
                            Text(text = l, fontSize = 12.sp, maxLines = 1, softWrap = false)
                        }
                    } else {
                        OutlinedButton(onClick = { loader = l }, shape = RoundedCornerShape(14.dp)) {
                            Text(text = l, fontSize = 12.sp, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }

        item {
            AoiButton(
                onClick = {
                    if (query.isBlank()) return@AoiButton
                    scope.launch {
                        searching = true
                        ModManager.search(query.trim(), state.mcVersion, loader)
                            .onSuccess { hits = it; if (it.isEmpty()) notify("Hech narsa topilmadi") }
                            .onFailure { notify("Qidiruv xatosi: ${it.message}") }
                        searching = false
                    }
                },
                enabled = !searching,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(text = if (searching) "Qidirilmoqda..." else "Qidirish", fontSize = 14.sp)
            }
        }

        items(hits, key = { it.projectId }) { h ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ModIcon(url = h.iconUrl, name = h.title, size = 56)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = h.title, fontSize = 15.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                        Text(
                            text = h.description,
                            fontSize = 12.sp,
                            maxLines = 2,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        AoiButton(
                            onClick = {
                                scope.launch {
                                    busy = h.projectId
                                    ModManager.install(h, state.mcVersion, loader, dir)
                                        .onSuccess {
                                            notify("$it yuklandi")
                                            refresh++
                                        }
                                        .onFailure { notify("Xato: ${it.message}") }
                                    busy = null
                                }
                            },
                            enabled = busy == null,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = if (busy == h.projectId) "Yuklanmoqda..." else "Yuklab olish",
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
