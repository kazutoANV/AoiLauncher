package uz.yunka.aoilauncher.ui.screens

import uz.yunka.aoilauncher.ui.theme.AoiButton
import uz.yunka.aoilauncher.ui.theme.entrance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import uz.yunka.aoilauncher.ui.loaderLabel
import uz.yunka.aoilauncher.ui.Destination

@Composable
fun HomeScreen(
    state: AppState,
    onLaunch: () -> Unit,
    onNavigate: (Destination) -> Unit,
    notify: (String) -> Unit
) {
    HomeCenterLayout(state, onLaunch, onNavigate, notify)
}

@Composable
private fun HeaderIcons(onNavigate: (Destination) -> Unit, notify: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { onNavigate(Destination.FILES) }) {
            Icon(Icons.Rounded.Folder, contentDescription = "Fayllar")
        }
        IconButton(onClick = { onNavigate(Destination.ACCOUNT) }) {
            Icon(Icons.Rounded.Group, contentDescription = "Akkauntlar")
        }
        IconButton(onClick = { notify("Yuklab olish keyingi bosqichda") }) {
            Icon(Icons.Rounded.Download, contentDescription = "Yuklab olish")
        }
        IconButton(onClick = { onNavigate(Destination.SETTINGS) }) {
            Icon(Icons.Rounded.Settings, contentDescription = "Sozlamalar")
        }
    }
}

@Composable
private fun Avatar(name: String, size: Int) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name.take(1).uppercase(),
            fontSize = (size / 3).sp,
            fontWeight = FontWeight.Medium,
            color = Color.White
        )
    }
}

@Composable
private fun VersionRow(state: AppState, onNavigate: (Destination) -> Unit) {
    val parts = listOf(state.mcVersion, loaderLabel(state.mcLoader))
    Row(
        modifier = Modifier.fillMaxWidth().entrance(0),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.ViewInAr,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(36.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = parts[0], fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(text = parts[1], fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(onClick = { onNavigate(Destination.VERSIONS) }) {
            Icon(Icons.Rounded.Settings, contentDescription = "Versiya sozlamalari")
        }
    }
}

@Composable
private fun HomeSideLayout(
    state: AppState,
    onLaunch: () -> Unit,
    onNavigate: (Destination) -> Unit,
    notify: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 110.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Aoi Launcher", fontSize = 20.sp, fontWeight = FontWeight.Medium)
            HeaderIcons(onNavigate, notify)
        }

        Row(modifier = Modifier.fillMaxWidth().weight(1f).padding(top = 8.dp)) {
            Spacer(modifier = Modifier.weight(1f))
            Card(
                modifier = Modifier
                    .weight(1.2f)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Avatar(state.playerName, 96)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = state.playerName, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                        Text(
                            text = "Offline",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        VersionRow(state, onNavigate)
                        AoiButton(
                            onClick = onLaunch,
                            modifier = Modifier.fillMaxWidth().height(56.dp).entrance(1),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(text = "Launch", fontSize = 17.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeCenterLayout(
    state: AppState,
    onLaunch: () -> Unit,
    onNavigate: (Destination) -> Unit,
    notify: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 110.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Aoi Launcher", fontSize = 20.sp, fontWeight = FontWeight.Medium)
            HeaderIcons(onNavigate, notify)
        }

        Column(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Avatar(state.playerName, 150)
            Spacer(modifier = Modifier.height(14.dp))
            Text(text = state.playerName, fontSize = 22.sp, fontWeight = FontWeight.Medium)
            Text(
                text = "Offline",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VersionRow(state, onNavigate)
                AoiButton(
                    onClick = onLaunch,
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Launch", fontSize = 18.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}
