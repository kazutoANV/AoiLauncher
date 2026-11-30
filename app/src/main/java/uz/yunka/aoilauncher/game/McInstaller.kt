package uz.yunka.aoilauncher.game

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * O'yin fayllarini yuklash: versiya JSON, client.jar, kutubxonalar, assetlar.
 * Java bu qismga kirmaydi, shuning uchun u alohida qadam bo'ladi.
 */
object McInstaller {

    suspend fun install(
        root: File,
        versionId: String,
        versionUrl: String,
        progress: (String) -> Unit
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val vDir = File(root, "versions/$versionId").apply { mkdirs() }

            progress("Versiya ma'lumoti yuklanmoqda...")
            val json = getText(versionUrl)
            File(vDir, "$versionId.json").writeText(json)
            val obj = JsonParser.parseString(json).asJsonObject

            progress("Asosiy fayl (client.jar)...")
            val client = obj.getAsJsonObject("downloads").getAsJsonObject("client")
            fetchVerified(
                client.get("url").asString,
                client.get("sha1").asString,
                File(vDir, "$versionId.jar")
            )

            val libs = obj.getAsJsonArray("libraries")
            var n = 0
            for (el in libs) {
                val lib = el.asJsonObject
                if (!allowed(lib)) continue
                val art = lib.getAsJsonObject("downloads")?.getAsJsonObject("artifact") ?: continue
                n++
                progress("Kutubxonalar: $n")
                fetchVerified(
                    art.get("url").asString,
                    art.get("sha1").asString,
                    File(root, "libraries/" + art.get("path").asString)
                )
            }

            progress("Asset indeksi...")
            val idx = obj.getAsJsonObject("assetIndex")
            val idxFile = File(root, "assets/indexes/${idx.get("id").asString}.json")
            fetchVerified(idx.get("url").asString, idx.get("sha1").asString, idxFile)

            val objects = JsonParser.parseString(idxFile.readText())
                .asJsonObject.getAsJsonObject("objects")
            var k = 0
            val total = objects.size()
            for ((_, v) in objects.entrySet()) {
                val hash = v.asJsonObject.get("hash").asString
                k++
                if (k % 100 == 0) progress("Assetlar: $k / $total")
                val f = File(root, "assets/objects/${hash.take(2)}/$hash")
                if (!f.isFile) {
                    fetchVerified("https://resources.download.minecraft.net/${hash.take(2)}/$hash", hash, f)
                }
            }
            progress("Yuklash tugadi")
        }
    }

    /** Qoidalar: faqat linux (Android) uchun ruxsat etilgan kutubxonalar. */
    private fun allowed(lib: JsonObject): Boolean {
        val rules = lib.getAsJsonArray("rules") ?: return true
        var ok = false
        for (r in rules) {
            val rule = r.asJsonObject
            val os = rule.getAsJsonObject("os")
            val osMatch = os == null || os.get("name")?.asString == "linux"
            if (!osMatch) continue
            ok = rule.get("action").asString == "allow"
        }
        return ok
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

    /** Fayl mavjud va SHA-1 mos bo'lsa qayta yuklanmaydi. */
    private fun fetchVerified(url: String, sha1: String, dest: File) {
        if (dest.isFile && sha1(dest) == sha1) return
        dest.parentFile?.mkdirs()
        val tmp = File(dest.parentFile, dest.name + ".part")
        val conn = URL(url).openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 15_000
            conn.readTimeout = 30_000
            if (conn.responseCode != 200) throw IllegalStateException("Yuklash xatosi: ${conn.responseCode}")
            conn.inputStream.use { input -> tmp.outputStream().use { input.copyTo(it) } }
        } finally {
            conn.disconnect()
        }
        val actual = sha1(tmp)
        if (actual != sha1) {
            tmp.delete()
            throw IllegalStateException("SHA-1 mos emas: ${dest.name}")
        }
        if (dest.exists()) dest.delete()
        tmp.renameTo(dest)
    }

    private fun sha1(f: File): String {
        val md = MessageDigest.getInstance("SHA-1")
        f.inputStream().use { input ->
            val buf = ByteArray(64 * 1024)
            while (true) {
                val n = input.read(buf)
                if (n <= 0) break
                md.update(buf, 0, n)
            }
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }
}
