package uz.yunka.aoilauncher.game

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.io.File

class InstallService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private lateinit var nm: NotificationManager

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        nm = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL, "Yuklashlar", NotificationManager.IMPORTANCE_LOW)
            )
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val rootPath = intent?.getStringExtra(InstallTasks.EXTRA_ROOT)
        val versionId = intent?.getStringExtra(InstallTasks.EXTRA_VERSION)
        val url = intent?.getStringExtra(InstallTasks.EXTRA_URL)
        val loader = intent?.getStringExtra(InstallTasks.EXTRA_LOADER)?.takeIf { it.isNotEmpty() }
        if (rootPath == null || versionId == null || url == null) {
            stopSelf()
            return START_NOT_STICKY
        }

        startFg(notification("Yuklash boshlandi", "Tayyorlanmoqda...", 0, true))

        val root = File(rootPath)
        scope.launch {
            val result = McInstaller.install(root, versionId, url) { onProgress(it) }
                .mapCatching {
                    if (loader == null) versionId
                    else McLoaderInstaller.install(root, loader, versionId) { onProgress(it) }.getOrThrow()
                }
            val text = result.fold(
                onSuccess = { "$it yuklandi" },
                onFailure = { "Xato: ${it.message}" }
            )
            InstallTasks.finish(text)
            nm.notify(
                NOTIF_ID,
                notification(if (result.isSuccess) "Yuklash tugadi" else "Yuklashda xato", text, 100, false)
            )
            stopForeground(STOP_FOREGROUND_DETACH)
            stopSelf()
        }
        return START_NOT_STICKY
    }

    private fun onProgress(p: InstallProgress) {
        InstallTasks.publish(p)
        val pct = if (p.total > 0) (p.fraction * 100).toInt() else 0
        val text = if (p.total > 0) {
            "${bytes(p.done)} / ${bytes(p.total)} · $pct% · ${bytes(p.bytesPerSec.toLong())}/s"
        } else {
            p.stage
        }
        nm.notify(NOTIF_ID, notification(p.stage, text, pct, true))
    }

    private fun startFg(n: Notification) {
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(NOTIF_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(NOTIF_ID, n)
        }
    }

    private fun notification(title: String, text: String, pct: Int, ongoing: Boolean): Notification =
        NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(title)
            .setContentText(text)
            .setProgress(100, pct, false)
            .setOngoing(ongoing)
            .setOnlyAlertOnce(true)
            .build()

    private fun bytes(b: Long): String = when {
        b < 1024 -> "$b B"
        b < 1024L * 1024 -> "%.1f KB".format(b / 1024.0)
        else -> "%.1f MB".format(b / 1048576.0)
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val CHANNEL = "downloads"
        const val NOTIF_ID = 42
    }
}
