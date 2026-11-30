package uz.yunka.aoilauncher.game

import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Fabric va Quilt loader'ni o'rnatish.
 * Ikkalasi ham rasmiy meta API'dan tayyor profil JSON beradi, shuning uchun
 * Java talab qilinmaydi. Forge/NeoForge o'rnatuvchisi Java'da ishlaydi (keyingi bosqich).
 */
object McLoaderInstaller {

    private const val FABRIC_MAVEN = "https://maven.fabricmc.net/"

    /** Qaytaradi: o'rnatilgan versiya id'si (masalan, fabric-loader-0.16.9-1.21.1). */
    suspend fun install(
        root: File,
        loader: String,
        mcVersion: String,
        progress: (InstallProgress) -> Unit
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val meta = when (loader) {
                "fabric" -> "https://meta.fabricmc.net/v2/versions/loader/$mcVersion"
                "quilt" -> "https://meta.quiltmc.org/v3/versions/loader/$mcVersion"
                else -> error("Bu loader hozircha qo'llanmaydi: $loader")
            }

            progress(InstallProgress("Loader versiyasi aniqlanmoqda", "", 0L, 0L, 0.0, -1L))
            val arr = JsonParser.parseString(getText(meta)).asJsonArray
            if (arr.size() == 0) error("Bu Minecraft versiyasi uchun loader topilmadi")
            val loaderVersion = arr[0].asJsonObject.getAsJsonObject("loader").get("version").asString

            val profileText = getText("$meta/$loaderVersion/profile/json")
            val profile = JsonParser.parseString(profileText).asJsonObject
            val id = profile.get("id").asString

            val vDir = File(root, "versions/$id").apply { mkdirs() }
            File(vDir, "$id.json").writeText(profileText)

            val libs = profile.getAsJsonArray("libraries").map { it.asJsonObject }
            libs.forEachIndexed { i, lib ->
                val name = lib.get("name").asString
                val path = mavenPath(name)
                val base = lib.get("url")?.asString ?: FABRIC_MAVEN
                val dest = File(root, "libraries/$path")
                progress(
                    InstallProgress(
                        "Loader kutubxonasi ${i + 1} / ${libs.size}",
                        path.substringAfterLast('/'),
                        0L, 0L, 0.0, -1L
                    )
                )
                if (!dest.isFile) download("${base.trimEnd('/')}/$path", dest)
            }
            id
        }
    }

    /** "group:artifact:version[:classifier]" -> group/artifact/version/artifact-version[-classifier].jar */
    private fun mavenPath(name: String): String {
        val parts = name.split(":")
        val group = parts[0].replace('.', '/')
        val artifact = parts[1]
        val version = parts[2]
        val classifier = if (parts.size > 3) "-${parts[3]}" else ""
        return "$group/$artifact/$version/$artifact-$version$classifier.jar"
    }

    private fun getText(url: String): String {
        val conn = URL(url).openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 15_000
            conn.readTimeout = 30_000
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
            if (conn.responseCode != 200) throw IllegalStateException("Yuklash xatosi: ${conn.responseCode}")
            conn.inputStream.use { input -> tmp.outputStream().use { input.copyTo(it) } }
        } finally {
            conn.disconnect()
        }
        if (dest.exists()) dest.delete()
        tmp.renameTo(dest)
    }
}
