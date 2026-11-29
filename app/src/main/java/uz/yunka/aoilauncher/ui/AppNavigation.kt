package uz.yunka.aoilauncher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.yunka.aoilauncher.ui.screens.AccountScreen
import uz.yunka.aoilauncher.ui.screens.HomeScreen
import uz.yunka.aoilauncher.ui.screens.ModsScreen
import uz.yunka.aoilauncher.ui.screens.SettingsScreen
import uz.yunka.aoilauncher.ui.screens.VersionsScreen

enum class AppTab(val label: String, val icon: ImageVector) {
    HOME("Bosh", Icons.Rounded.Home),
    VERSIONS("Versiya", Icons.Rounded.Layers),
    MODS("Modlar", Icons.Rounded.Extension),
    ACCOUNT("Akkaunt", Icons.Rounded.Person),
    SETTINGS("Sozlama", Icons.Rounded.Settings)
}

@Composable
fun AppNavigation() {
    var current by remember { mutableStateOf(AppTab.HOME) }
    var playerName by remember { mutableStateOf("Yunka") }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 96.dp)
        ) {
            when (current) {
                AppTab.HOME -> HomeScreen(playerName = playerName, onLaunch = { })
                AppTab.VERSIONS -> VersionsScreen()
                AppTab.MODS -> ModsScreen()
                AppTab.ACCOUNT -> AccountScreen(
                    playerName = playerName,
                    onNameChange = { playerName = it }
                )
                AppTab.SETTINGS -> SettingsScreen()
            }
        }

        FloatingNav(
            current = current,
            onSelect = { current = it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 20.dp)
        )
    }
}

@Composable
private fun FloatingNav(
    current: AppTab,
    onSelect: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppTab.values().forEach { tab ->
                NavItem(
                    tab = tab,
                    selected = tab == current,
                    onClick = { onSelect(tab) }
                )
            }
        }
    }
}

@Composable
private fun NavItem(tab: AppTab, selected: Boolean, onClick: () -> Unit) {
    val bg = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
    val fg = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
    else MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(imageVector = tab.icon, contentDescription = tab.label, tint = fg)
        Text(text = tab.label, fontSize = 11.sp, color = fg)
    }
}
