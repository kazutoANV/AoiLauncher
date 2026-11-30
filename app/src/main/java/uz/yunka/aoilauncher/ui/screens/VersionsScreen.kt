package uz.yunka.aoilauncher.ui.screens

import uz.yunka.aoilauncher.ui.theme.AoiButton

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.yunka.aoilauncher.game.InstallProgress
import uz.yunka.aoilauncher.game.InstallTasks
import uz.yunka.aoilauncher.game.McManifest
import uz.yunka.aoilauncher.game.McVersion
import uz.yunka.aoilauncher.game.McLoaderInstaller
import uz.yunka.aoilauncher.game.McInstaller
import uz.yunka.aoilauncher.ui.AppState

private val loaderTabs = listOf(
    "vanilla" to "Vanilla",
    "fabric" to "Fabric",
    "quilt" to "Quilt",
    "forge" to "Forge",
    "neoforge" to "NeoForge"
)

fun formatBytes(b: Long): String = when {
    b < 1024 -> "$b B"
    b < 1024L * 1024 -> "%.1f KB".format(b / 1024.0)
    else -> "%.1f MB".format(b / 1048576.0)
}

fun formatEta(sec: Long): String = when {
    sec < 0 -> "hisoblanmoqda"
    sec < 60 -> "$sec s"
    else -> "${sec / 60} daq ${sec % 60} s"
}

@Composable
fun VersionsScreen(state: AppState) {
    val ctx = LocalContext.current
    var versions by remember { mutableStateOf<List<McVersion>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var showSnapshots by remember { mutableStateOf(false) }
    var reloadKey by remember { mutableStateOf(0) }
    var loader by remember { mutableStateOf(state.mcLoader) }
    var supported by remember { mutableStateOf<Set<String>?>(null) }

    val running = InstallTasks.running
    val p: InstallProgress? = InstallTasks.progress
    val msg: String? = InstallTasks.message

    LaunchedEffect(reloadKey) {
        loading = true
        error = null
        McManifest.load(state.storageRoot, force = reloadKey > 0)
            .onSuccess { versions = it }
            .onFailure { error = it.message ?: "Versiyalar yuklanmadi" }
        loading = false
    }

    LaunchedEffect(loader) {
        supported = null
        if (loader == "fabric" || loader == "quilt") {
            McManifest.supportedGameVersions(loader)
                .onSuccess { supported = it }
                .onFailure { InstallTasks.info("Loader ro'yxati xatosi: ${it.message}") }
        }
    }

    val shown = versions.filter { v ->
        (showSnapshots || v.type == "release") && (supported == null || v.id in supported!!)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                loaderTabs.forEach { (id, label) ->
                    if (id == loader) {
                        AoiButton(onClick = { loader = id; state.updateLoader(id) }, shape = RoundedCornerShape(14.dp)) {
                            Text(text = label, fontSize = 13.sp, maxLines = 1, softWrap = false)
                        }
                    } else {
                        OutlinedButton(onClick = { loader = id; state.updateLoader(id) }, shape = RoundedCornerShape(14.dp)) {
                            Text(text = label, fontSize = 13.sp, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                AoiButton(onClick = { showSnapshots = !showSnapshots }, shape = RoundedCornerShape(16.dp)) {
                    Icon(
                        imageVector = if (showSnapshots) Icons.Rounded.Science else Icons.Rounded.Flag,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = if (showSnapshots) "Hammasi" else "Relizlar", fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = { reloadKey++ }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Yangilash")
                }
            }
        }

        if (loader == "forge" || loader == "neoforge") {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Warning, contentDescription = null)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "${loaderTabs.first { it.first == loader }.second} o'rnatuvchisi Java talab qiladi. Keyingi bosqichda qo'shiladi.",
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        if (loader == "vanilla" || loader == "fabric" || loader == "quilt") {
            item {
                AoiButton(
                    onClick = {
                        val v = versions.firstOrNull { it.id == state.mcVersion }
                        if (v == null) {
                            InstallTasks.info("Avval versiya ro'yxatini yuklang")
                        } else {
                            InstallTasks.start(
                                ctx, state.storageRoot, v.id, v.url,
                                if (loader == "vanilla") null else loader
                            )
                        }
                    },
                    enabled = !running,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = if (running) Icons.Rounded.HourglassEmpty else Icons.Rounded.Download,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when {
                            running -> "Yuklanmoqda..."
                            loader == "vanilla" -> "Tanlangan versiyani yuklash"
                            else -> "${loaderTabs.first { it.first == loader }.second} loaderni o'rnatish"
                        },
                        fontSize = 14.sp
                    )
                }
            }
        }

        if (running && p != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LinearProgressIndicator(progress = { p.fraction }, modifier = Modifier.fillMaxWidth())
                        if (p.total > 0) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Inventory2, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${formatBytes(p.done)} / ${formatBytes(p.total)} · ${(p.fraction * 100).toInt()}%",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Speed, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${formatBytes(p.bytesPerSec.toLong())}/s · qolgan ${formatEta(p.etaSec)}",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Place, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${p.stage}${if (p.file.isNotEmpty()) ": ${p.file}" else ""}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = "Ilovadan chiqsangiz ham yuklash davom etadi.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        msg?.let { text ->
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (text.startsWith("Xato") || text.contains("Avval")) Icons.Rounded.Error else Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = text, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        if (loading) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }

        error?.let { err ->
            item {
                Text(text = "Xato: $err", fontSize = 14.sp, color = MaterialTheme.colorScheme.error)
            }
        }

        items(shown, key = { it.id }) { v ->
            val selected = v.id == state.mcVersion
            Card(
                modifier = Modifier.fillMaxWidth().clickable { state.updateMcVersion(v.id) },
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (v.type == "release") Icons.Rounded.Flag else Icons.Rounded.Science,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (v.type == "release") "Reliz" else v.type,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = v.releaseTime.take(10),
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
