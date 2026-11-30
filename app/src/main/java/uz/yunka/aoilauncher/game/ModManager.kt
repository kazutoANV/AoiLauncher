package uz.yunka.aoilauncher.game

import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class LocalMod(val file: File) {
    val enabled: Boolean get() = file.name.endsWith(".jar")
    val displayName: String get() = file.name.removeSuffix(".disabled").removeSuffix(".jar")
}

data class ModHit(
    val projectId: String,
    val title: String,
    val description: String,
    val downloads: Int,
    val iconUrl: String?
)

/** Mahalliy modlar va Modrinth (ochiq API) orqali qidirish. */
object ModManager {
    private const val UA = "AoiLauncher/0.11 (https://github.com/kazutoANV/AoiLauncher)"
    private const val API = "https://api.modrinth.com/v2"

    fun modsDir(root: File, mcVersion: String): File =
        File(root, "versions/$mcVersion/mods").apply { mkdirs() }

    fun list(dir: File): List<LocalMod> =
        (dir.listFiles()
            ?.filter { it.name.endsWith(".jar") || it.name.endsWith(".jar.disabled") }
            ?.sortedBy { it.name }
            ?: emptyList()).map { LocalMod(it) }

    /** Yoqish/o'chirish: fayl nomining oxiriga .disabled qo'shiladi yoki olib tashlanadi. */
    fun toggle(mod: LocalMod) {
        val target = if (mod.enabled) {
            File(mod.file.parentFile, mod.file.name + ".disabled")
        } else {
            File(mod.file.parentFile, mod.file.name.removeSuffix(".disabled"))
        }
        mod.file.renameTo(target)
    }

    fun delete(mod: LocalMod) {
        mod.file.delete()
    }

    suspend fun search(query: String, mcVersion: String, loader: String): Result<List<ModHit>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val facets = "[[\"project_type:mod\"],[\"versions:$mcVersion\"],[\"categories:$loader\"]]"
                val url = "$API/search?query=${enc(query)}&facets=${enc(facets)}&limit=20"
                val root = JsonParser.parseString(get(url)).asJsonObject
                root.getAsJsonArray("hits").map { el ->
                    val o = el.asJsonObject
                    ModHit(
                        projectId = o.get("project_id").asString,
                        title = o.get("title").asString,
                        description = o.get("description").asString,
                        downloads = o.get("downloads").asInt,
                        iconUrl = o.get("icon_url")?.takeIf { !it.isJsonNull }?.asString
                    )
                }
            }
        }

    suspend fun install(hit: ModHit, mcVersion: String, loader: String, dir: File): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val gv = enc("[\"$mcVersion\"]")
                val ld = enc("[\"$loader\"]")
                val versions = JsonParser.parseString(
                    get("$API/project/${hit.projectId}/version?game_versions=$gv&loaders=$ld")
                ).asJsonArray
                if (versions.size() == 0) error("Bu versiya uchun mos fayl topilmadi")
                val file = versions[0].asJsonObject.getAsJsonArray("files")[0].asJsonObject
                val url = file.get("url").asString
                val name = file.get("filename").asString
                download(url, File(dir, name))
                name
            }
        }

    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8")

    private fun get(url: String): String {
        val conn = URL(url).openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 15_000
            conn.readTimeout = 30_000
            conn.setRequestProperty("User-Agent", UA)
            if (conn.responseCode != 200) throw IllegalStateException("Server xatosi: ${conn.responseCode}")
            return conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun download(url: String, dest: File) {
        dest.parentFile?.mkdirs()
        val tmp = File(dest.parentFile, dest.name + ".part")
        val conn = URL(url).openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 15_000
            conn.readTimeout = 60_000
            conn.setRequestProperty("User-Agent", UA)
            if (conn.responseCode != 200) throw IllegalStateException("Yuklash xatosi: ${conn.responseCode}")
            conn.inputStream.use { input -> tmp.outputStream().use { input.copyTo(it) } }
        } finally {
            conn.disconnect()
        }
        if (dest.exists()) dest.delete()
        tmp.renameTo(dest)
    }
}
