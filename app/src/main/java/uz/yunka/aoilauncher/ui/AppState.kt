package uz.yunka.aoilauncher.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class AppState(context: Context) {
    private val prefs = context.getSharedPreferences("aoi_launcher", Context.MODE_PRIVATE)

    val versionNames = listOf(
        "1.21.1 · Fabric",
        "1.20.4 · Forge",
        "1.19.4 · Vanilla",
        "1.21.4 · NeoForge"
    )
    val modNames = listOf("Sodium", "Lithium", "Iris", "Jade", "Mod Menu", "Xaero Map")

    var playerName by mutableStateOf(prefs.getString("name", "Yunka") ?: "Yunka")
        private set
    var selectedVersion by mutableStateOf(prefs.getInt("version", 0))
        private set
    var darkMode by mutableStateOf(prefs.getBoolean("dark", false))
        private set
    var ramGb by mutableStateOf(prefs.getFloat("ram", 4f))
        private set
    var vibrate by mutableStateOf(prefs.getBoolean("vibrate", true))
        private set
    var autoUpdate by mutableStateOf(prefs.getBoolean("autoupdate", false))
        private set
    var palette by mutableStateOf(prefs.getInt("palette", 0))
        private set

    var mouseSensitivity by mutableStateOf(prefs.getInt("mouse_sens", 100))
        private set
    var virtualMouseSize by mutableStateOf(prefs.getInt("vmouse_size", 14))
        private set
    var gyroscope by mutableStateOf(prefs.getBoolean("gyro", false))
        private set
    var gamepadEnabled by mutableStateOf(prefs.getBoolean("gamepad", true))
        private set
    var versionIsolation by mutableStateOf(prefs.getBoolean("isolation", true))
        private set
    var skipIntegrity by mutableStateOf(prefs.getBoolean("skip_integrity", false))
        private set
    var logsEnabled by mutableStateOf(prefs.getBoolean("logs", false))
        private set
    var jvmArgs by mutableStateOf(prefs.getString("jvm_args", "") ?: "")
        private set

    val modOn = mutableStateListOf<Boolean>()
    val profiles = mutableStateListOf<String>()

    init {
        val saved = prefs.getString("mods", null)?.split(",")
        modNames.forEachIndexed { i, _ ->
            val v = saved?.getOrNull(i)
            modOn.add(if (v != null) v == "1" else i == 0 || i == 1 || i == 4)
        }
        profiles.addAll((prefs.getString("profiles", "Asosiy") ?: "Asosiy").split("|"))
    }

    fun updateName(v: String) {
        playerName = v
        prefs.edit().putString("name", v).apply()
    }

    fun updateVersion(i: Int) {
        selectedVersion = i
        prefs.edit().putInt("version", i).apply()
    }

    fun updateDark(v: Boolean) {
        darkMode = v
        prefs.edit().putBoolean("dark", v).apply()
    }

    fun updateRam(v: Float) {
        ramGb = v
        prefs.edit().putFloat("ram", v).apply()
    }

    fun updateVibrateEnabled(v: Boolean) {
        vibrate = v
        prefs.edit().putBoolean("vibrate", v).apply()
    }

    fun updateAutoUpdateEnabled(v: Boolean) {
        autoUpdate = v
        prefs.edit().putBoolean("autoupdate", v).apply()
    }

    fun updatePalette(i: Int) {
        palette = i
        prefs.edit().putInt("palette", i).apply()
    }

    fun updateMod(i: Int, v: Boolean) {
        modOn[i] = v
        prefs.edit().putString("mods", modOn.joinToString(",") { if (it) "1" else "0" }).apply()
    }

    fun addProfile(name: String) {
        profiles.add(name)
        prefs.edit().putString("profiles", profiles.joinToString("|")).apply()
    }

    fun updateMouseSensitivity(v: Int) {
        mouseSensitivity = v
        prefs.edit().putInt("mouse_sens", v).apply()
    }

    fun updateVirtualMouseSize(v: Int) {
        virtualMouseSize = v
        prefs.edit().putInt("vmouse_size", v).apply()
    }

    fun updateGyroscope(v: Boolean) {
        gyroscope = v
        prefs.edit().putBoolean("gyro", v).apply()
    }

    fun updateGamepadEnabled(v: Boolean) {
        gamepadEnabled = v
        prefs.edit().putBoolean("gamepad", v).apply()
    }

    fun updateVersionIsolation(v: Boolean) {
        versionIsolation = v
        prefs.edit().putBoolean("isolation", v).apply()
    }

    fun updateSkipIntegrity(v: Boolean) {
        skipIntegrity = v
        prefs.edit().putBoolean("skip_integrity", v).apply()
    }

    fun updateLogsEnabled(v: Boolean) {
        logsEnabled = v
        prefs.edit().putBoolean("logs", v).apply()
    }

    fun updateJvmArgs(v: String) {
        jvmArgs = v
        prefs.edit().putString("jvm_args", v).apply()
    }

    var resolutionScale by mutableStateOf(prefs.getInt("res_scale", 100))
        private set
    var gameFullscreen by mutableStateOf(prefs.getBoolean("game_fullscreen", true))
        private set
    var sustainedPerformance by mutableStateOf(prefs.getBoolean("sustained", false))
        private set
    var maxRefreshRate by mutableStateOf(prefs.getBoolean("max_refresh", true))
        private set
    var useVulkanGraphics by mutableStateOf(prefs.getBoolean("vulkan_api", false))
        private set

    fun updateResolutionScale(v: Int) {
        resolutionScale = v
        prefs.edit().putInt("res_scale", v).apply()
    }

    fun updateGameFullscreen(v: Boolean) {
        gameFullscreen = v
        prefs.edit().putBoolean("game_fullscreen", v).apply()
    }

    fun updateSustainedPerformance(v: Boolean) {
        sustainedPerformance = v
        prefs.edit().putBoolean("sustained", v).apply()
    }

    fun updateMaxRefreshRate(v: Boolean) {
        maxRefreshRate = v
        prefs.edit().putBoolean("max_refresh", v).apply()
    }

    fun updateUseVulkanGraphics(v: Boolean) {
        useVulkanGraphics = v
        prefs.edit().putBoolean("vulkan_api", v).apply()
    }
}
