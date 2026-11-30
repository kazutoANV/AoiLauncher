package uz.yunka.aoilauncher.game

import android.content.Context
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream
import org.apache.commons.compress.compressors.xz.XZCompressorInputStream
import java.io.BufferedInputStream
import java.io.File
import java.nio.file.Files
import java.nio.file.Paths
import java.util.concurrent.TimeUnit

/** Java runtime (OpenJDK) ni ilova ichiga o'rnatish: tar.xz ni ochish va bin/java ni tekshirish. */
object JavaRuntime {

    val supportedVersions = listOf(17, 21, 25)

    fun dir(root: File, ver: Int): File = File(root, "runtimes/jre-$ver")

    fun javaBin(root: File, ver: Int): File = File(dir(root, ver), "bin/java")

    fun isInstalled(root: File, ver: Int): Boolean =
        javaBin(root, ver).isFile && File(dir(root, ver), ".ok").isFile

    private fun archiveName(): String? = when (Build.SUPPORTED_ABIS.firstOrNull()) {
        "arm64-v8a" -> "bin-arm64.tar.xz"
        "armeabi-v7a" -> "bin-arm.tar.xz"
        "x86_64" -> "bin-x86_64.tar.xz"
        "x86" -> "bin-x86.tar.xz"
        else -> null
    }

    suspend fun install(
        context: Context,
        root: File,
        ver: Int,
        progress: (String) -> Unit
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            if (isInstalled(root, ver)) return@runCatching "Java $ver allaqachon o'rnatilgan"

            val asset = archiveName() ?: error("Bu qurilma arxitekturasi qo'llanmaydi")
            val d = dir(root, ver)
            d.deleteRecursively()
            d.mkdirs()

            progress("Java $ver ochilmoqda")
            context.assets.open("runtimes/jre-$ver/$asset").use { raw ->
                TarArchiveInputStream(XZCompressorInputStream(BufferedInputStream(raw))).use { tar ->
                    while (true) {
                        val e = tar.nextTarEntry ?: break
                        val name = e.name.removePrefix("./").trimEnd('/')
                        if (name.isEmpty()) continue
                        val out = File(d, name)
                        if (!out.canonicalPath.startsWith(d.canonicalPath + File.separator)) {
                            error("Noto'g'ri yo'l: $name")
                        }
                        when {
                            e.isDirectory -> out.mkdirs()
                            e.isSymbolicLink -> {
                                out.parentFile?.mkdirs()
                                Files.deleteIfExists(out.toPath())
                                Files.createSymbolicLink(out.toPath(), Paths.get(e.linkName))
                            }
                            else -> {
                                out.parentFile?.mkdirs()
                                out.outputStream().use { tar.copyTo(it) }
                                if ((e.mode and 0x49) != 0) out.setExecutable(true, false)
                            }
                        }
                    }
                }
            }

            javaBin(root, ver).setExecutable(true, false)
            val version = context.assets.open("runtimes/jre-$ver/version").bufferedReader().use { it.readText().trim() }
            File(d, ".ok").writeText(version)
            "Java $ver tayyor ($version)"
        }
    }

    /** Haqiqiy Java versiyasini bin/java -version orqali o'qiydi. */
    fun versionLine(root: File, ver: Int): String? = runCatching {
        val p = ProcessBuilder(javaBin(root, ver).absolutePath, "-version")
            .redirectErrorStream(true)
            .start()
        val out = p.inputStream.bufferedReader().use { it.readText() }
        p.waitFor(10, TimeUnit.SECONDS)
        out.lineSequence().firstOrNull()
    }.getOrNull()
}
