package uz.yunka.aoilauncher.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.material.icons.rounded.Folder
import uz.yunka.aoilauncher.ui.screens.FilesScreen
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import uz.yunka.aoilauncher.ui.screens.AboutScreen
import uz.yunka.aoilauncher.ui.screens.ControlsScreen
import uz.yunka.aoilauncher.ui.screens.GamepadScreen
import uz.yunka.aoilauncher.ui.screens.GameSettingsScreen
import uz.yunka.aoilauncher.ui.screens.AccountScreen
import uz.yunka.aoilauncher.ui.screens.CategoryScreen
import uz.yunka.aoilauncher.ui.screens.HomeScreen
import uz.yunka.aoilauncher.ui.screens.LauncherSettingsScreen
import uz.yunka.aoilauncher.ui.screens.ModsScreen
import uz.yunka.aoilauncher.ui.screens.ProfilesScreen
import uz.yunka.aoilauncher.ui.screens.RendererScreen
import uz.yunka.aoilauncher.ui.screens.SettingsScreen
import uz.yunka.aoilauncher.ui.screens.ThemesScreen
import uz.yunka.aoilauncher.ui.screens.VersionsScreen

enum class Destination(val title: String, val icon: ImageVector) {
    HOME("Bosh", Icons.Rounded.Home),
    VERSIONS("Versiya", Icons.Rounded.Layers),
    MODS("Modlar", Icons.Rounded.Extension),
    ACCOUNT("Akkaunt", Icons.Rounded.Person),
    SETTINGS("Sozlamalar", Icons.Rounded.Settings),
    PROFILES("Profillar", Icons.Rounded.AccountCircle),
    THEMES("Mavzular", Icons.Rounded.Palette),
    SERVERS("Serverlar", Icons.Rounded.Dns),
    RESOURCES("Resurs paketlari", Icons.Rounded.Brush),
    SHADERS("Shader paketlari", Icons.Rounded.WbSunny),
    SAVES("Saqlashlar", Icons.Rounded.Save),
    SCREENSHOTS("Skrinshotlar", Icons.Rounded.PhotoCamera),
    CONTROLS("Boshqaruv", Icons.Rounded.Tune),
    GAMEPAD("Gamepad", Icons.Rounded.SportsEsports),
    GAME_SETTINGS("O'yin sozlamalari", Icons.Rounded.Settings),
    RENDERER("Renderer", Icons.Rounded.Tv),
    LAUNCHER("Launcher sozlamalari", Icons.Rounded.Apps),
    FILES("Fayl menejeri", Icons.Rounded.Folder),
    ABOUT("Haqida", Icons.Rounded.Info)
}

private val bottomTabs = listOf(
    Destination.HOME,
    Destination.VERSIONS,
    Destination.MODS,
    Destination.ACCOUNT
)

private val drawerItems = listOf(
    Destination.FILES,
    Destination.PROFILES,
    Destination.THEMES,
    Destination.SERVERS,
    Destination.RESOURCES,
    Destination.SHADERS,
    Destination.SAVES,
    Destination.SCREENSHOTS,
    Destination.CONTROLS,
    Destination.GAMEPAD,
    Destination.GAME_SETTINGS,
    Destination.RENDERER,
    Destination.LAUNCHER,
    Destination.SETTINGS,
    Destination.ABOUT
)

@Composable
fun AppNavigation(state: AppState) {
    var current by remember { mutableStateOf(Destination.HOME) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val notify: (String) -> Unit = { msg ->
        scope.launch { snackbar.showSnackbar(msg) }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        text = "Aoi Launcher",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(start = 28.dp, top = 24.dp, bottom = 12.dp)
                    )
                    drawerItems.forEach { dest ->
                        NavigationDrawerItem(
                            label = { Text(dest.title) },
                            selected = current == dest,
                            onClick = {
                                current = dest
                                scope.launch { drawerState.close() }
                            },
                            icon = { Icon(dest.icon, contentDescription = dest.title) },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )
                    }
                }
            }
        }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopBar(
                title = current.title,
                onMenu = { scope.launch { drawerState.open() } }
            )

            Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                AnimatedContent(
                    targetState = current,
                    transitionSpec = {
                        if (!state.pageTransition) {
                            EnterTransition.None togetherWith ExitTransition.None
                        } else {
                            // Fade aniq sezilishi uchun davomiylik 420ms (tezlikka bog'liq), chiqish yumshoq
                            val d = (420 / state.animationSpeed).toInt().coerceIn(180, 900)
                            val inSpec = tween<Float>(d, easing = FastOutSlowInEasing)
                            val outSpec = tween<Float>(d / 2, easing = FastOutSlowInEasing)
                            (fadeIn(inSpec) + scaleIn(initialScale = 0.96f, animationSpec = inSpec))
                                .togetherWith(fadeOut(outSpec) + scaleOut(targetScale = 1.03f, animationSpec = outSpec))
                        }
                    },
                    label = "screen",
                    modifier = Modifier.fillMaxSize()
                ) { dest ->
                    val scrollState = rememberScrollState()
                    val scrollable = dest != Destination.VERSIONS && dest != Destination.MODS && dest != Destination.FILES
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(if (scrollable) Modifier.verticalScroll(scrollState) else Modifier)
                            .padding(bottom = if (scrollable) 120.dp else 0.dp)
                    ) {
                        ScreenFor(dest, state, notify, { current = it })
                    }
                }

                FloatingNav(
                    current = current,
                    onSelect = { current = it },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 4.dp)
                )

                SnackbarHost(
                    hostState = snackbar,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 104.dp)
                )
            }
        }
    }
}

@Composable
private fun ScreenFor(
    dest: Destination,
    state: AppState,
    notify: (String) -> Unit,
    onNavigate: (Destination) -> Unit
) {
    when (dest) {
        Destination.HOME -> HomeScreen(
            state = state,
            onLaunch = {
                val root = state.storageRoot
                val javaVer = uz.yunka.aoilauncher.game.LaunchCommand.requiredJava(root, state.mcVersion)
                if (!uz.yunka.aoilauncher.game.JavaRuntime.isInstalled(root, javaVer)) {
                    notify("Java $javaVer o'rnatilmagan. Avval Sozlamalar > Java runtime dan o'rnating.")
                } else {
                    uz.yunka.aoilauncher.game.LaunchCommand.build(
                        root = root,
                        versionId = state.mcVersion,
                        playerName = state.playerName,
                        ramGb = state.ramGb,
                        extraJvmArgs = state.jvmArgs,
                        javaBin = uz.yunka.aoilauncher.game.JavaRuntime.javaBin(root, javaVer)
                    ).onSuccess { spec ->
                        val logDir = java.io.File(root, "logs").apply { mkdirs() }
                        java.io.File(logDir, "launch.txt").writeText(spec.describe())
                        uz.yunka.aoilauncher.game.LaunchCommand.startJvm(root, javaVer, spec)
                        notify("JVM ishga tushirildi. Log: logs/game.txt")
                    }.onFailure { notify("Xato: ${it.message}") }
                }
            },
            onNavigate = onNavigate,
            notify = notify
        )
        Destination.VERSIONS -> VersionsScreen(state)
        Destination.MODS -> ModsScreen(state, notify)
        Destination.ACCOUNT -> AccountScreen(state, notify)
        Destination.SETTINGS -> SettingsScreen(state, notify)
        Destination.PROFILES -> ProfilesScreen(state, notify)
        Destination.THEMES -> ThemesScreen(state)
        Destination.SERVERS -> CategoryScreen(
            "Serverlar",
            "Serverlar ro'yxati keyingi bosqichda ulanadi."
        )
        Destination.RESOURCES -> CategoryScreen(
            "Resurs paketlari",
            "Resurs paketlari keyingi bosqichda ulanadi."
        )
        Destination.SHADERS -> CategoryScreen(
            "Shader paketlari",
            "Shader paketlari keyingi bosqichda ulanadi."
        )
        Destination.SAVES -> CategoryScreen(
            "Saqlashlar",
            "Dunyo saqlashlari keyingi bosqichda ulanadi."
        )
        Destination.SCREENSHOTS -> CategoryScreen(
            "Skrinshotlar",
            "Skrinshotlar keyingi bosqichda ulanadi."
        )
        Destination.CONTROLS -> ControlsScreen(state)
        Destination.GAMEPAD -> GamepadScreen(state)
        Destination.GAME_SETTINGS -> GameSettingsScreen(state)
        Destination.RENDERER -> RendererScreen(state)
        Destination.LAUNCHER -> LauncherSettingsScreen(state)
        Destination.FILES -> FilesScreen(state, notify)
        Destination.ABOUT -> AboutScreen()
    }
}

@Composable
private fun TopBar(title: String, onMenu: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(64.dp)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onMenu) {
            Icon(
                imageVector = Icons.Rounded.Menu,
                contentDescription = "Menyu",
                tint = MaterialTheme.colorScheme.onBackground
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun FloatingNav(
    current: Destination,
    onSelect: (Destination) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            bottomTabs.forEach { dest ->
                NavItem(
                    dest = dest,
                    selected = dest == current,
                    onClick = { onSelect(dest) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun NavItem(
    dest: Destination,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        animationSpec = tween(200),
        label = "navBg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
        else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(200),
        label = "navFg"
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.06f else 1f,
        animationSpec = tween(200),
        label = "navScale"
    )

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = dest.icon,
            contentDescription = dest.title,
            tint = fg,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = dest.title,
            fontSize = 11.sp,
            color = fg,
            maxLines = 1,
            softWrap = false
        )
    }
}
