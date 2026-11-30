package uz.yunka.aoilauncher.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

data class Account(val name: String, val type: String)
data class Profile(val name: String, val version: Int)

class AppState(context: Context) {
    private val prefs = context.getSharedPreferences("aoi_launcher", Context.MODE_PRIVATE)
    val storageRoot: java.io.File = (context.getExternalFilesDir(null) ?: context.filesDir).also { it.mkdirs() }

    val versionNames = listOf(
        "1.21.1 · Fabric",
        "1.20.4 · Forge",
        "1.19.4 · Vanilla",
        "1.21.4 · NeoForge"
    )
    val modNames = listOf("Sodium", "Lithium", "Iris", "Jade", "Mod Menu", "Xaero Map")

    val accounts = mutableStateListOf<Account>()
    var selectedAccount by mutableStateOf(prefs.getInt("sel_account", 0))
        private set
    val playerName: String
        get() = accounts.getOrNull(selectedAccount)?.name ?: "Mehmon"

    val profiles = mutableStateListOf<Profile>()
    var selectedProfile by mutableStateOf(prefs.getInt("sel_profile", 0))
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
    var animationSpeed by mutableStateOf(prefs.getFloat("anim_speed", 1f))
        private set
    var pageTransition by mutableStateOf(prefs.getBoolean("page_transition", true))
        private set
    var blurDp by mutableStateOf(prefs.getInt("blur_dp", 0))
        private set
    var backgroundOpacity by mutableStateOf(prefs.getInt("bg_opacity", 20))
        private set
    var videoVolume by mutableStateOf(prefs.getInt("video_volume", 100))
        private set
    var logRetentionDays by mutableStateOf(prefs.getInt("log_days", 7))
        private set
    var easterEggs by mutableStateOf(prefs.getBoolean("easter", true))
        private set
    var uiFullscreen by mutableStateOf(prefs.getBoolean("ui_fullscreen", true))
        private set

    val modOn = mutableStateListOf<Boolean>()

    init {
        val savedMods = prefs.getString("mods", null)?.split(",")
        modNames.forEachIndexed { i, _ ->
            val v = savedMods?.getOrNull(i)
            modOn.add(if (v != null) v == "1" else i == 0 || i == 1 || i == 4)
        }

        val savedAccounts = prefs.getString("accounts", null)
        if (savedAccounts.isNullOrEmpty()) {
            accounts.add(Account("Yunka", "Offline"))
        } else {
            savedAccounts.split("|").forEach { part ->
                val pieces = part.split(":")
                if (pieces.size >= 2) accounts.add(Account(pieces.dropLast(1).joinToString(":"), pieces.last()))
            }
        }

        val savedProfiles = prefs.getString("profiles", null)
        if (savedProfiles.isNullOrEmpty()) {
            profiles.add(Profile("Asosiy", 0))
        } else {
            savedProfiles.split("|").forEach { part ->
                val pieces = part.split(":")
                if (pieces.size >= 2) {
                    profiles.add(Profile(pieces.dropLast(1).joinToString(":"), pieces.last().toIntOrNull() ?: 0))
                }
            }
        }
    }

    private fun saveAccounts() {
        prefs.edit().putString("accounts", accounts.joinToString("|") { "${it.name}:${it.type}" }).apply()
    }

    private fun saveProfiles() {
        prefs.edit().putString("profiles", profiles.joinToString("|") { "${it.name}:${it.version}" }).apply()
    }

    /** Qaytaradi: null bo'lsa muvaffaqiyat, aks holda xato matni. */
    fun addOfflineAccount(raw: String): String? {
        val n = raw.trim()
        if (n.isEmpty()) return "Foydalanuvchi nomi kerak"
        if (n.length !in 3..16) return "3 dan 16 gacha belgi bo'lsin"
        if (!n.matches(Regex("[A-Za-z0-9_]+"))) return "Faqat lotin harf, raqam va _ ishlating"
        if (accounts.any { it.name.equals(n, ignoreCase = true) }) return "Bu nom allaqachon bor"
        accounts.add(Account(n, "Offline"))
        saveAccounts()
        return null
    }

    fun selectAccount(i: Int) {
        if (i !in accounts.indices) return
        selectedAccount = i
        prefs.edit().putInt("sel_account", i).apply()
    }

    fun removeAccount(i: Int) {
        if (accounts.size <= 1 || i !in accounts.indices) return
        accounts.removeAt(i)
        saveAccounts()
        if (selectedAccount >= accounts.size || selectedAccount == i) selectAccount(0)
    }

    fun addProfile(raw: String, version: Int): String? {
        val n = raw.trim().replace('|', ' ').replace(':', ' ')
        if (n.isEmpty()) return "Profil nomi kerak"
        if (profiles.any { it.name.equals(n, ignoreCase = true) }) return "Bu nom allaqachon bor"
        profiles.add(Profile(n, version))
        saveProfiles()
        return null
    }

    fun selectProfile(i: Int) {
        if (i !in profiles.indices) return
        selectedProfile = i
        prefs.edit().putInt("sel_profile", i).apply()
        updateVersion(profiles[i].version)
    }

    fun removeProfile(i: Int) {
        if (profiles.size <= 1 || i !in profiles.indices) return
        profiles.removeAt(i)
        saveProfiles()
        if (selectedProfile >= profiles.size || selectedProfile == i) selectProfile(0)
    }

    fun updateVersion(v: Int) {
        selectedVersion = v
        prefs.edit().putInt("version", v).apply()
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

    fun updateAnimationSpeed(v: Float) {
        animationSpeed = v
        prefs.edit().putFloat("anim_speed", v).apply()
    }

    fun updatePageTransition(v: Boolean) {
        pageTransition = v
        prefs.edit().putBoolean("page_transition", v).apply()
    }

    fun updateBlurDp(v: Int) {
        blurDp = v
        prefs.edit().putInt("blur_dp", v).apply()
    }

    fun updateBackgroundOpacity(v: Int) {
        backgroundOpacity = v
        prefs.edit().putInt("bg_opacity", v).apply()
    }

    fun updateVideoVolume(v: Int) {
        videoVolume = v
        prefs.edit().putInt("video_volume", v).apply()
    }

    fun updateLogRetentionDays(v: Int) {
        logRetentionDays = v
        prefs.edit().putInt("log_days", v).apply()
    }

    fun updateEasterEggs(v: Boolean) {
        easterEggs = v
        prefs.edit().putBoolean("easter", v).apply()
    }

    fun updateUiFullscreen(v: Boolean) {
        uiFullscreen = v
        prefs.edit().putBoolean("ui_fullscreen", v).apply()
    }

    var homeLayout by mutableStateOf(1)
        private set

    fun updateHomeLayout(i: Int) {
        homeLayout = i
        prefs.edit().putInt("home_layout", i).apply()
    }

    var mcLoader by mutableStateOf(prefs.getString("mc_loader", "vanilla") ?: "vanilla")
        private set

    fun updateLoader(v: String) {
        mcLoader = v
        prefs.edit().putString("mc_loader", v).apply()
    }

    var mcVersion by mutableStateOf(prefs.getString("mc_version", "1.21.1") ?: "1.21.1")
        private set

    fun updateMcVersion(v: String) {
        mcVersion = v
        prefs.edit().putString("mc_version", v).apply()
    }

    var customPrimary by mutableStateOf(prefs.getInt("custom_color", 0xFF7C4DFF.toInt()))
        private set

    fun updateCustomColor(argb: Int) {
        customPrimary = argb
        prefs.edit().putInt("custom_color", argb).apply()
    }
}

/** Loader id -> ko'rinadigan nom. */
fun loaderLabel(id: String): String = when (id) {
    "fabric" -> "Fabric"
    "quilt" -> "Quilt"
    "forge" -> "Forge"
    "neoforge" -> "NeoForge"
    else -> "Vanilla"
}
