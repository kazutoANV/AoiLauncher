package uz.yunka.aoilauncher.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import uz.yunka.aoilauncher.game.McInstaller
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.yunka.aoilauncher.game.McManifest
import uz.yunka.aoilauncher.game.McVersion
import uz.yunka.aoilauncher.ui.AppState

@Composable
fun VersionsScreen(state: AppState) {
    var versions by remember { mutableStateOf<List<McVersion>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var showSnapshots by remember { mutableStateOf(false) }
    var reloadKey by remember { mutableStateOf(0) }
    var installing by remember { mutableStateOf(false) }
    var installMsg by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(reloadKey) {
        loading = true
        error = null
        McManifest.load(state.storageRoot, force = reloadKey > 0)
            .onSuccess { versions = it }
            .onFailure { error = it.message ?: "Versiyalar yuklanmadi" }
        loading = false
    }

    val shown = versions.filter { showSnapshots || it.type == "release" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = { showSnapshots = !showSnapshots },
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(text = if (showSnapshots) "Hammasi" else "Relizlar", fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = { reloadKey++ }) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Yangilash")
            }
        }

        Button(
            onClick = {
                val v = versions.firstOrNull { it.id == state.mcVersion }
                if (v == null) {
                    installMsg = "Avval versiya ro'yxatini yuklang"
                } else {
                    scope.launch {
                        installing = true
                        McInstaller.install(state.storageRoot, v.id, v.url) { installMsg = it }
                            .onSuccess { installMsg = "${v.id} yuklandi" }
                            .onFailure { installMsg = "Xato: ${it.message}" }
                        installing = false
                    }
                }
            },
            enabled = !installing,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(text = if (installing) "Yuklanmoqda..." else "Tanlangan versiyani yuklash", fontSize = 14.sp)
        }

        installMsg?.let {
            Text(text = it, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        if (loading) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator()
            }
        }

        error?.let {
            Text(text = "Xato: $it", fontSize = 14.sp, color = MaterialTheme.colorScheme.error)
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(shown, key = { it.id }) { v ->
                val selected = v.id == state.mcVersion
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            state.updateMcVersion(v.id)
                        },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (selected) Icons.Rounded.RadioButtonChecked else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = v.id, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                            Text(
                                text = "${if (v.type == "release") "Reliz" else v.type} · ${v.releaseTime.take(10)}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
