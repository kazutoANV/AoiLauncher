package uz.yunka.aoilauncher.ui.screens

import uz.yunka.aoilauncher.ui.theme.AoiButton

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import uz.yunka.aoilauncher.game.JavaRuntime
import uz.yunka.aoilauncher.ui.AppState

@Composable
fun JavaRuntimeCard(state: AppState) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf<Int?>(null) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Build, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Java runtime", fontSize = 15.sp, fontWeight = FontWeight.Medium)
            }
            Text(
                text = "Minecraft versiyasiga mos Java o'rnatiladi",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            JavaRuntime.supportedVersions.forEach { ver ->
                val installed = JavaRuntime.isInstalled(state.storageRoot, ver)
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Java $ver", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Text(
                            text = if (installed) "O'rnatilgan" else "O'rnatilmagan",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    AoiButton(
                        onClick = {
                            scope.launch {
                                busy = ver
                                status = null
                                JavaRuntime.install(ctx, state.storageRoot, ver) { status = it }
                                    .onSuccess { status = it }
                                    .onFailure { status = "Xato: ${it.message}" }
                                busy = null
                            }
                        },
                        enabled = busy == null && !installed,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = if (installed) Icons.Rounded.CheckCircle else Icons.Rounded.Download,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                busy == ver -> "..."
                                installed -> "Tayyor"
                                else -> "O'rnatish"
                            },
                            fontSize = 13.sp
                        )
                    }
                }
            }

            status?.let {
                Text(text = it, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
