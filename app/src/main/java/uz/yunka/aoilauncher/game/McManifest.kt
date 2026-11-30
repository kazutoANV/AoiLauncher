package uz.yunka.aoilauncher.game

import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.TimeUnit

data class McVersion(
    val id: String,
    val type: String,
    val releaseTime: String,
    val url: String
)

/** Mojang rasmiy versiya manifesti (ochiq API). Bir kunlik kesh bilan. */
object McManifest {
    private const val MANIFEST_URL = "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"
    private const val CACHE_NAME = "version_manifest_v2.json"

    suspend fun load(dir: File, force: Boolean): Result<List<McVersion>> = withContext(Dispatchers.IO) {
        runCatching {
            val cache = File(dir, CACHE_NAME)
            val fresh = cache.isFile &&
                    cache.lastModified() + TimeUnit.DAYS.toMillis(1) > System.currentTimeMillis()
            val text = if (!force && fresh) {
                cache.readText()
            } else {
                download().also { cache.writeText(it) }
            }
            parse(text)
        }
    }

    private fun download(): String {
        val conn = URL(MANIFEST_URL).openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 15_000
            conn.readTimeout = 20_000
            val code = conn.responseCode
            if (code != 200) throw IllegalStateException("Server xatosi: $code")
            return conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    fun parse(text: String): List<McVersion> {
        val root = JsonParser.parseString(text).asJsonObject
        return root.getAsJsonArray("versions").map { el ->
            val o = el.asJsonObject
            McVersion(
                id = o.get("id").asString,
                type = o.get("type").asString,
                releaseTime = o.get("releaseTime").asString,
                url = o.get("url").asString
            )
        }
    }

    /** Fabric/Quilt qo'llab-quvvatlaydigan Minecraft versiyalari (rasmiy meta API). */
    fun supportedGameVersions(loader: String): Result<Set<String>> = runCatching {
        val url = when (loader) {
            "fabric" -> "https://meta.fabricmc.net/v2/versions/game"
            "quilt" -> "https://meta.quiltmc.org/v3/versions/game"
            else -> error("Bu loader uchun ro'yxat yo'q")
        }
        val conn = URL(url).openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 15_000
            conn.readTimeout = 20_000
            if (conn.responseCode != 200) throw IllegalStateException("Server xatosi: ${conn.responseCode}")
            val arr = JsonParser.parseString(conn.inputStream.bufferedReader().use { it.readText() }).asJsonArray
            arr.map { it.asJsonObject.get("version").asString }.toSet()
        } finally {
            conn.disconnect()
        }
    }
}
