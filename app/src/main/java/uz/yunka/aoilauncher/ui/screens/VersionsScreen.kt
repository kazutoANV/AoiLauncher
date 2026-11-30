package uz.yunka.aoilauncher.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import uz.yunka.aoilauncher.game.InstallProgress
import uz.yunka.aoilauncher.game.McInstaller
import uz.yunka.aoilauncher.game.McLoaderInstaller
import uz.yunka.aoilauncher.game.McManifest
import uz.yunka.aoilauncher.game.McVersion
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
    val scope = rememberCoroutineScope()
    var versions by remember { mutableStateOf<List<McVersion>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var showSnapshots by remember { mutableStateOf(false) }
    var reloadKey by remember { mutableStateOf(0) }
    var loader by remember { mutableStateOf("vanilla") }
    var supported by remember { mutableStateOf<Set<String>?>(null) }

    var installing by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf<InstallProgress?>(null) }
    var installMsg by remember { mutableStateOf<String?>(null) }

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
                .onFailure { installMsg = "Loader ro'yxati xatosi: ${it.message}" }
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
                        Button(onClick = { loader = id }, shape = RoundedCornerShape(14.dp)) {
                            Text(text = label, fontSize = 13.sp, maxLines = 1, softWrap = false)
                        }
                    } else {
                        OutlinedButton(onClick = { loader = id }, shape = RoundedCornerShape(14.dp)) {
                            Text(text = label, fontSize = 13.sp, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { showSnapshots = !showSnapshots },
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(text = if (showSnapshots) "🧪 Hammasi" else "🎯 Relizlar", fontSize = 14.sp)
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
                    Text(
                        text = "🛠️ ${loaderTabs.first { it.first == loader }.second} o'rnatuvchisi Java talab qiladi. " +
                                "Bu funksiya keyingi bosqichda qo'shiladi.",
                        fontSize = 13.sp,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        if (loader == "vanilla" || loader == "fabric" || loader == "quilt") {
            item {
                Button(
                    onClick = {
                        val v = versions.firstOrNull { it.id == state.mcVersion }
                        if (v == null) {
                            installMsg = "⚠️ Avval versiya ro'yxatini yuklang"
                        } else {
                            scope.launch {
                                installing = true
                                installMsg = null
                                progress = null
                                val res: Result<String> = if (loader == "vanilla") {
                                    McInstaller.install(state.storageRoot, v.id, v.url) { progress = it }
                                        .map { v.id }
                                } else {
                                    McInstaller.install(state.storageRoot, v.id, v.url) { progress = it }
                                        .mapCatching {
                                            McLoaderInstaller.install(state.storageRoot, loader, v.id) { progress = it }
                                                .getOrThrow()
                                        }
                                }
                                res.onSuccess { installMsg = "✅ $it yuklandi" }
                                    .onFailure { installMsg = "❌ Xato: ${it.message}" }
                                installing = false
                            }
                        }
                    },
                    enabled = !installing,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = if (installing) "⏳ Yuklanmoqda..." else if (loader == "vanilla") "⬇️ Tanlangan versiyani yuklash" else "⬇️ ${loaderTabs.first { it.first == loader }.second} loaderni o'rnatish",
                        fontSize = 14.sp
                    )
                }
            }
        }

        val p = progress
        if (installing && p != null) {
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
                        Text(
                            text = "📦 ${formatBytes(p.done)} / ${formatBytes(p.total)} · ${(p.fraction * 100).toInt()}%",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        }
                        Text(
                            text = "🚀 ${formatBytes(p.bytesPerSec.toLong())}/s · ⏱️ qolgan: ${formatEta(p.etaSec)}",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "📍 ${p.stage}${if (p.file.isNotEmpty()) ": ${p.file}" else ""}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        installMsg?.let { msg ->
            item {
                Text(text = msg, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                Text(text = "❌ $err", fontSize = 14.sp, color = MaterialTheme.colorScheme.error)
            }
        }

        items(shown, key = { it.id }) { v ->
            val selected = v.id == state.mcVersion
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { state.updateMcVersion(v.id) },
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
                            text = "${if (v.type == "release") "🎯 Reliz" else "🧪 ${v.type}"} · 📅 ${v.releaseTime.take(10)}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
