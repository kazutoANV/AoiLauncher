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

    fun setName(v: String) {
        playerName = v
        prefs.edit().putString("name", v).apply()
    }

    fun setVersion(i: Int) {
        selectedVersion = i
        prefs.edit().putInt("version", i).apply()
    }

    fun setDark(v: Boolean) {
        darkMode = v
        prefs.edit().putBoolean("dark", v).apply()
    }

    fun setRam(v: Float) {
        ramGb = v
        prefs.edit().putFloat("ram", v).apply()
    }

    fun setVibrateEnabled(v: Boolean) {
        vibrate = v
        prefs.edit().putBoolean("vibrate", v).apply()
    }

    fun setAutoUpdateEnabled(v: Boolean) {
        autoUpdate = v
        prefs.edit().putBoolean("autoupdate", v).apply()
    }

    fun setMod(i: Int, v: Boolean) {
        modOn[i] = v
        prefs.edit().putString("mods", modOn.joinToString(",") { if (it) "1" else "0" }).apply()
    }

    fun addProfile(name: String) {
        profiles.add(name)
        prefs.edit().putString("profiles", profiles.joinToString("|")).apply()
    }
}
