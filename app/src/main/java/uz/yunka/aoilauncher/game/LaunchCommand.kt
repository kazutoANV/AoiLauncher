package uz.yunka.aoilauncher.game

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.io.File
import java.util.UUID
import uz.yunka.aoilauncher.game.JavaRuntime
import com.oracle.dalvik.VMLauncher

/** Ishga tushirish buyrug'i: Java yo'li, JVM argumentlari, classpath va o'yin argumentlari. */
data class LaunchSpec(
    val javaBin: File,
    val jvmArgs: List<String>,
    val mainClass: String,
    val gameArgs: List<String>,
    val workDir: File,
    val classpathCount: Int
) {
    /** Java argv: [java, jvm args..., mainClass, game args...] */
    fun argv(): List<String> = listOf(javaBin.absolutePath) + jvmArgs + mainClass + gameArgs

    fun describe(): String = buildString {
        appendLine("Java: ${javaBin.absolutePath}")
        appendLine("Main: $mainClass")
        appendLine("Classpath: $classpathCount ta jar")
        appendLine("Papka: ${workDir.absolutePath}")
        appendLine("JVM: ${jvmArgs.joinToString(" ")}")
        append("O'yin: ${gameArgs.joinToString(" ")}")
    }
}

/**
 * Versiya JSON (McInstaller o'rnatgan) dan ishga tushirish buyrug'ini yasaydi.
 * Zalith 2 ning argument qoidalari asosida, Aoi uchun soddalashtirilgan.
 */
object LaunchCommand {

    fun build(
        root: File,
        versionId: String,
        playerName: String,
        ramGb: Float,
        extraJvmArgs: String,
        javaBin: File
    ): Result<LaunchSpec> = runCatching {
        val vDir = File(root, "versions/$versionId")
        val jsonFile = File(vDir, "$versionId.json")
        require(jsonFile.isFile) { "Versiya topilmadi: $versionId. Avval Versiyalar bo'limidan yuklang." }
        val json = JsonParser.parseString(jsonFile.readText()).asJsonObject

        val mainClass = json.get("mainClass")?.asString ?: error("mainClass yo'q")
        val assetIndex = json.getAsJsonObject("assetIndex")?.get("id")?.asString ?: "legacy"
        val versionType = json.get("type")?.asString ?: "release"
        val nativesDir = File(vDir, "natives").apply { mkdirs() }

        val cp = mutableListOf<String>()
        val clientJar = File(vDir, "$versionId.jar")
        require(clientJar.isFile) { "client.jar topilmadi" }
        cp += clientJar.absolutePath

        json.getAsJsonArray("libraries")?.forEach { el ->
            val lib = el.asJsonObject
            if (!allowed(lib)) return@forEach
            val artifact = lib.getAsJsonObject("downloads")?.getAsJsonObject("artifact") ?: return@forEach
            val path = artifact.get("path")?.asString ?: return@forEach
            val f = File(root, "libraries/$path")
            if (!f.isFile) return@forEach
            // Native kutubxonalar (lwjgl natives) classpath'ga emas, natives papkasiga
            if (path.contains("natives")) extractNatives(f, nativesDir) else cp += f.absolutePath
        }

        val uuid = UUID.nameUUIDFromBytes("OfflinePlayer:$playerName".toByteArray()).toString().replace("-", "")
        val vars = mapOf(
            "auth_player_name" to playerName,
            "version_name" to versionId,
            "version_type" to versionType,
            "game_directory" to vDir.absolutePath,
            "assets_root" to File(root, "assets").absolutePath,
            "assets_index_name" to assetIndex,
            "auth_uuid" to uuid,
            "auth_access_token" to "0",
            "auth_session" to "0",
            "user_type" to "legacy",
            "user_properties" to "{}",
            "clientid" to "",
            "auth_xuid" to "",
            "resolution_width" to "854",
            "resolution_height" to "480",
            "natives_directory" to nativesDir.absolutePath,
            "launcher_name" to "AoiLauncher",
            "launcher_version" to "0.17.0",
            "classpath" to cp.joinToString(":")
        )

        val jvm = mutableListOf("-Xmx${(ramGb * 1024).toInt()}M", "-Djava.library.path=${nativesDir.absolutePath}")
        json.getAsJsonObject("arguments")?.getAsJsonArray("jvm")?.let { jvm += flatten(it, vars) }
        jvm += extraJvmArgs.split(" ").filter { it.isNotBlank() }
        // Eski formatda jvm argumentlari yo'q bo'lsa classpath qo'shamiz
        if (json.getAsJsonObject("arguments")?.getAsJsonArray("jvm") == null) {
            jvm += listOf("-cp", cp.joinToString(":"))
        }

        val game = when {
            json.getAsJsonObject("arguments")?.getAsJsonArray("game") != null ->
                flatten(json.getAsJsonObject("arguments").getAsJsonArray("game"), vars)
            json.get("minecraftArguments") != null ->
                substitute(json.get("minecraftArguments").asString, vars).split(" ").filter { it.isNotBlank() }
            else -> emptyList()
        }

        LaunchSpec(
            javaBin = javaBin,
            jvmArgs = jvm,
            mainClass = mainClass,
            gameArgs = game,
            workDir = vDir,
            classpathCount = cp.size
        )
    }


    /** Versiya talab qiladigan Java major versiyasi (javaVersion.majorVersion), default 17. */
    fun requiredJava(root: File, versionId: String): Int = runCatching {
        val json = JsonParser.parseString(File(root, "versions/$versionId/$versionId.json").readText()).asJsonObject
        json.getAsJsonObject("javaVersion")?.get("majorVersion")?.asInt ?: 17
    }.getOrDefault(17)

    /**
     * JVM ni alohida thread'da ishga tushiradi (pojavexec -> JLI_Launch).
     * Xato bo'lsa logs/game.txt ga yoziladi. Eslatma: JVM ilova jarayonida ishlaydi.
     */
    fun startJvm(root: File, javaVer: Int, spec: LaunchSpec) {
        val home = JavaRuntime.dir(root, javaVer)
        val libDirs = listOf("lib", "lib/server", "lib/jli").map { File(home, it).absolutePath }
        val logFile = File(File(root, "logs").apply { mkdirs() }, "game.txt")
        android.system.Os.setenv("JAVA_HOME", home.absolutePath, true)
        android.system.Os.setenv("LD_LIBRARY_PATH", libDirs.joinToString(":"), true)
        val argv = spec.argv().toTypedArray()
        Thread({
            runCatching {
                logFile.writeText("JVM boshlanmoqda...\n${spec.describe()}\n")
                val code = VMLauncher.launchJVM(argv)
                logFile.appendText("JVM tugadi, kod: $code\n")
            }.onFailure {
                logFile.appendText("Xato: ${it}\n")
            }
        }, "jvm-main").start()
    }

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

    /** Qoidali (rules) argumentlarni tekshirib, faqat oddiy stringlarni oladi. */
    private fun flatten(arr: JsonArray, vars: Map<String, String>): List<String> {
        val out = mutableListOf<String>()
        for (el in arr) {
            if (el.isJsonPrimitive) {
                out += substitute(el.asString, vars)
            } else if (el.isJsonObject) {
                val obj = el.asJsonObject
                if (!rulesAllowFeatures(obj)) continue
                val v = obj.get("value") ?: continue
                if (v.isJsonArray) v.asJsonArray.forEach { out += substitute(it.asString, vars) }
                else out += substitute(v.asString, vars)
            }
        }
        return out
    }

    /** Demo/xususiy xususiyatlar (features) argumentlari o'tkazib yuboriladi. */
    private fun rulesAllowFeatures(obj: JsonObject): Boolean {
        val rules = obj.getAsJsonArray("rules") ?: return true
        var ok = false
        for (r in rules) {
            val rule = r.asJsonObject
            if (rule.has("features")) {
                if (rule.get("action").asString == "allow") return false
                continue
            }
            val os = rule.getAsJsonObject("os")
            val osMatch = os == null || os.get("name")?.asString == "linux"
            if (!osMatch) continue
            ok = rule.get("action").asString == "allow"
        }
        return ok
    }

    private fun substitute(s: String, vars: Map<String, String>): String {
        var out = s
        for ((k, v) in vars) out = out.replace("\${$k}", v)
        return out
    }

    /** Natives jar ichidan .so fayllarni natives papkasiga chiqaradi. */
    private fun extractNatives(jar: File, dest: File) {
        java.util.zip.ZipFile(jar).use { zip ->
            zip.entries().asSequence()
                .filter { !it.isDirectory && it.name.endsWith(".so") }
                .forEach { e ->
                    val out = File(dest, File(e.name).name)
                    if (!out.exists()) zip.getInputStream(e).use { i -> out.outputStream().use { i.copyTo(it) } }
                }
        }
    }
}
