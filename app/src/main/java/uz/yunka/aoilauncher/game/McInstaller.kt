package uz.yunka.aoilauncher.game

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/** Yuklash holati: bosqich, fayl, bayt, tezlik va qolgan vaqt. */
data class InstallProgress(
    val stage: String,
    val file: String,
    val done: Long,
    val total: Long,
    val bytesPerSec: Double,
    val etaSec: Long
) {
    val fraction: Float
        get() = if (total > 0) (done.toDouble() / total).toFloat().coerceIn(0f, 1f) else 0f
}

private class Tracker(var total: Long, private val emit: (InstallProgress) -> Unit) {
    var done = 0L
    var stage = ""
    var file = ""
    private val start = System.currentTimeMillis()
    private var last = 0L

    fun add(n: Long) {
        done += n
        if (System.currentTimeMillis() - last >= 200) push()
    }

    fun set(stage: String, file: String = "") {
        this.stage = stage
        this.file = file
        push()
    }

    fun push() {
        val now = System.currentTimeMillis()
        last = now
        val elapsed = (now - start).coerceAtLeast(1L) / 1000.0
        val speed = done / elapsed
        val eta = if (speed > 0) ((total - done).coerceAtLeast(0L) / speed).toLong() else -1L
        emit(InstallProgress(stage, file, done, total, speed, eta))
    }
}

object McInstaller {

    suspend fun install(
        root: File,
        versionId: String,
        versionUrl: String,
        progress: (InstallProgress) -> Unit
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val t = Tracker(0L, progress)
            val vDir = File(root, "versions/$versionId").apply { mkdirs() }

            t.set("Versiya ma'lumoti yuklanmoqda")
            val json = getText(versionUrl)
            File(vDir, "$versionId.json").writeText(json)
            val obj = JsonParser.parseString(json).asJsonObject

            val client = obj.getAsJsonObject("downloads").getAsJsonObject("client")
            val libs = obj.getAsJsonArray("libraries")
                .map { it.asJsonObject }
                .filter { allowed(it) && it.getAsJsonObject("downloads")?.getAsJsonObject("artifact") != null }
            val libBytes = libs.sumOf {
                it.getAsJsonObject("downloads").getAsJsonObject("artifact").get("size").asLong
            }
            t.total = client.get("size").asLong + libBytes

            val idx = obj.getAsJsonObject("assetIndex")
            val idxFile = File(root, "assets/indexes/${idx.get("id").asString}.json")
            t.set("Asset indeksi", idxFile.name)
            fetchVerified(idx.get("url").asString, idx.get("sha1").asString, idxFile,
                idx.get("size")?.asLong ?: 0L, t)

            val objects = JsonParser.parseString(idxFile.readText())
                .asJsonObject.getAsJsonObject("objects")
            t.total += objects.entrySet().sumOf { it.value.asJsonObject.get("size").asLong }

            t.set("Asosiy fayl (client.jar)", "$versionId.jar")
            fetchVerified(
                client.get("url").asString,
                client.get("sha1").asString,
                File(vDir, "$versionId.jar"),
                client.get("size").asLong,
                t
            )

            libs.forEach { lib ->
                val art = lib.getAsJsonObject("downloads").getAsJsonObject("artifact")
                val path = art.get("path").asString
                t.set("Kutubxona", path.substringAfterLast('/'))
                fetchVerified(
                    art.get("url").asString,
                    art.get("sha1").asString,
                    File(root, "libraries/$path"),
                    art.get("size").asLong,
                    t
                )
            }

            for ((_, v) in objects.entrySet()) {
                val o = v.asJsonObject
                val hash = o.get("hash").asString
                val f = File(root, "assets/objects/${hash.take(2)}/$hash")
                if (!f.isFile || sha1(f) != hash) {
                    t.set("Asset", hash.take(10))
                    fetchVerified(
                        "https://resources.download.minecraft.net/${hash.take(2)}/$hash",
                        hash, f, o.get("size").asLong, t
                    )
                } else {
                    t.add(o.get("size").asLong)
                }
            }

            t.set("Yuklash tugadi")
            t.push()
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

    /** Fayl mavjud va SHA-1 mos bo'lsa o'tkaziladi, aks holda bayt-bayt yuklanadi. */
    private fun fetchVerified(url: String, sha1: String, dest: File, size: Long, t: Tracker) {
        if (dest.isFile && sha1(dest) == sha1) {
            t.add(size)
            return
        }
        dest.parentFile?.mkdirs()
        val tmp = File(dest.parentFile, dest.name + ".part")
        val conn = URL(url).openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 15_000
            conn.readTimeout = 30_000
            if (conn.responseCode != 200) throw IllegalStateException("Yuklash xatosi: ${conn.responseCode}")
            conn.inputStream.use { input ->
                tmp.outputStream().use { out ->
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        val n = input.read(buf)
                        if (n <= 0) break
                        out.write(buf, 0, n)
                        t.add(n.toLong())
                    }
                }
            }
        } finally {
            conn.disconnect()
        }
        if (sha1(tmp) != sha1) {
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
