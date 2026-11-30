package uz.yunka.aoilauncher.game

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import java.io.File

/** Yuklash holati: ekrandan chiqsangiz ham saqlanadi. Yuklashni InstallService bajaradi. */
object InstallTasks {
    const val EXTRA_ROOT = "root"
    const val EXTRA_VERSION = "version"
    const val EXTRA_URL = "url"
    const val EXTRA_LOADER = "loader"

    private val main = Handler(Looper.getMainLooper())

    var progress by mutableStateOf<InstallProgress?>(null)
        private set
    var running by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(null)
        private set

    fun start(context: Context, root: File, versionId: String, url: String, loader: String?) {
        if (running) return
        running = true
        message = null
        progress = null
        val intent = Intent(context, InstallService::class.java)
            .putExtra(EXTRA_ROOT, root.absolutePath)
            .putExtra(EXTRA_VERSION, versionId)
            .putExtra(EXTRA_URL, url)
            .putExtra(EXTRA_LOADER, loader ?: "")
        ContextCompat.startForegroundService(context, intent)
    }

    fun info(text: String) {
        message = text
    }

    internal fun publish(p: InstallProgress) {
        main.post { progress = p }
    }

    internal fun finish(text: String) {
        main.post {
            running = false
            progress = null
            message = text
        }
    }
}
