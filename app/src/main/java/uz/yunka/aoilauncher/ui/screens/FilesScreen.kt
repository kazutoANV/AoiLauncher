package uz.yunka.aoilauncher.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material3.AlertDialog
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
import java.io.File

private fun formatSize(bytes: Long): String = when {
    bytes < 1024 -> "$bytes B"
    bytes < 1024L * 1024 -> "${bytes / 1024} KB"
    else -> "${bytes / (1024L * 1024)} MB"
}

@Composable
fun FilesScreen(state: AppState, notify: (String) -> Unit) {
    val root = state.storageRoot
    var current by remember { mutableStateOf(root) }
    var refresh by remember { mutableStateOf(0) }
    var showNew by remember { mutableStateOf(false) }
    var folderName by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf<String?>(null) }

    val entries = remember(current, refresh) {
        (current.listFiles()?.toList() ?: emptyList())
            .sortedWith(compareBy<File>({ !it.isDirectory }, { it.name.lowercase() }))
    }
    val relative = current.absolutePath.removePrefix(root.absolutePath).ifEmpty { "/" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { current = current.parentFile ?: root },
                    enabled = current != root
                ) {
                    Icon(Icons.Rounded.ArrowUpward, contentDescription = "Yuqoriga")
                }
                Text(
                    text = relative,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = {
                    folderName = ""
                    nameError = null
                    showNew = true
                }) {
                    Icon(Icons.Rounded.CreateNewFolder, contentDescription = "Yangi papka")
                }
            }
        }

        if (entries.isEmpty()) {
            Text(
                text = "Bu papka bo'sh",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp)
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(entries, key = { it.absolutePath }) { f ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = f.isDirectory) { current = f },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (f.isDirectory) Icons.Rounded.Folder else Icons.Rounded.InsertDriveFile,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = f.name, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                            Text(
                                text = if (f.isDirectory) "Papka" else formatSize(f.length()),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = {
                            val ok = f.deleteRecursively()
                            refresh++
                            notify(if (ok) "O'chirildi: ${f.name}" else "O'chirib bo'lmadi")
                        }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "O'chirish")
                        }
                    }
                }
            }
        }
    }

    if (showNew) {
        AlertDialog(
            onDismissRequest = { showNew = false },
            title = { Text("Yangi papka") },
            text = {
                OutlinedTextField(
                    value = folderName,
                    onValueChange = {
                        folderName = it
                        nameError = null
                    },
                    label = { Text("Papka nomi") },
                    singleLine = true,
                    isError = nameError != null,
                    supportingText = { nameError?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val n = folderName.trim()
                    when {
                        n.isEmpty() -> nameError = "Nom kerak"
                        n.contains('/') || n.contains('\\') -> nameError = "Nomda / belgisi bo'lmasin"
                        File(current, n).exists() -> nameError = "Bu nom band"
                        else -> {
                            File(current, n).mkdirs()
                            showNew = false
                            refresh++
                            notify("Papka yaratildi")
                        }
                    }
                }) { Text("Yaratish") }
            },
            dismissButton = {
                TextButton(onClick = { showNew = false }) { Text("Bekor qilish") }
            }
        )
    }
}
