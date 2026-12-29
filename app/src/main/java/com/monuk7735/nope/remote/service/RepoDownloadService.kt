package com.monuk7735.nope.remote.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.monuk7735.nope.remote.BuildConfig
import com.monuk7735.nope.remote.service.RepoDownloadManager.DownloadMode
import com.monuk7735.nope.remote.service.RepoDownloadManager.RepositoryInfo
import com.monuk7735.nope.remote.utils.NotificationHelper
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

/**
 * Downloads IR databases. A request only names a [RepositoryInfo]; the address always comes from
 * that list. New data is prepared next to the installed copy and replaces it in one step, so a
 * failed update never loses a working database.
 */
class RepoDownloadService : Service() {

    private val scope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())
    private val jobs = HashMap<RepositoryInfo, Job>()
    private var wakeLock: PowerManager.WakeLock? = null

    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            // GitHub redirects to its CDN. Never follow a redirect to plain HTTP.
            .followSslRedirects(false)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val info = intent?.getStringExtra(EXTRA_DIRECTORY)?.let(RepositoryInfo::fromDirectory)
        when (intent?.action) {
            ACTION_START_DOWNLOAD -> {
                // Must happen even for an invalid request, or the system stops the app.
                showForeground(info?.title.orEmpty())
                if (info != null) start(info)
            }
            ACTION_STOP_DOWNLOAD -> jobs[info]?.cancel()
        }
        stopIfIdle()
        return START_NOT_STICKY
    }

    private fun showForeground(title: String) {
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        } else {
            0
        }
        val notification = NotificationHelper.createDownloadNotification(this, title, null)
        ServiceCompat.startForeground(
            this,
            NotificationHelper.NOTIFICATION_ID_DOWNLOAD,
            notification,
            type,
        )
    }

    private fun start(info: RepositoryInfo) {
        if (jobs[info]?.isActive == true) return
        jobs[info] = scope.launch {
            acquireWakeLock()
            RepoDownloadManager.updateState(info, RepoState(DownloadState.DOWNLOADING))
            RepoDownloadManager.log("Downloading ${info.title}")
            try {
                withContext(Dispatchers.IO) { install(info) }
                RepoDownloadManager.updateState(info, RepoState(DownloadState.INSTALLED))
                RepoDownloadManager.log("Installed ${info.title}")
            } catch (e: CancellationException) {
                RepoDownloadManager.log("Cancelled ${info.title}")
                RepoDownloadManager.resetState(this@RepoDownloadService, info)
                throw e
            } catch (e: Exception) {
                RepoDownloadManager.log("Failed to install ${info.title}: ${e.message}")
                RepoDownloadManager.updateState(
                    info,
                    RepoState(DownloadState.ERROR, error = e.message ?: e.javaClass.simpleName),
                )
            }
        }.also { job ->
            job.invokeOnCompletion {
                scope.launch {
                    if (jobs[info] === job) jobs.remove(info)
                    stopIfIdle()
                }
            }
        }
    }

    private suspend fun install(info: RepositoryInfo) {
        val repos = File(filesDir, "repos").apply { mkdirs() }
        val target = File(repos, info.directoryName)
        val staging = File(repos, ".${info.directoryName}.new")
        val archive = File(cacheDir, "${info.directoryName}.download")
        RepoDownloadManager.deleteTree(staging)
        staging.mkdirs()
        try {
            if (info.mode == DownloadMode.DIRECT_FILE) {
                val url = RepoUrlResolver.resolveLatestIrextDbUrl(client, info.url)
                download(url, File(staging, url.substringAfterLast('/')), info)
            } else {
                download(info.url, archive, info)
                extract(archive, staging, info)
            }
            replace(target, staging)
        } finally {
            archive.delete()
            RepoDownloadManager.deleteTree(staging)
        }
    }

    /** The old database stays until the new one is in its place, and returns if that fails. */
    private fun replace(target: File, staging: File) {
        val old = File(target.parentFile, ".${target.name}.old")
        RepoDownloadManager.deleteTree(old)
        if (target.exists() && !target.renameTo(old)) {
            throw IOException("Could not replace the database")
        }
        if (!staging.renameTo(target)) {
            old.renameTo(target)
            throw IOException("Could not store the database")
        }
        RepoDownloadManager.deleteTree(old)
    }

    private suspend fun extract(archive: File, staging: File, info: RepositoryInfo) {
        val context = kotlin.coroutines.coroutineContext
        RepoDownloadManager.updateState(info, RepoState(DownloadState.EXTRACTING))
        notifyProgress(info, null)
        val extractor = ArchiveExtractor(
            target = staging,
            filter = info.contentFilter,
            checkCancelled = { context.ensureActive() },
        )
        archive.inputStream().use { input ->
            if (info.mode == DownloadMode.TAR_XZ) {
                extractor.untarXz(input)
            } else {
                extractor.unzip(input)
            }
        }
        if (extractor.fileCount == 0) throw IOException("The archive contains no IR codes")
        RepoDownloadManager.log("Extracted ${extractor.fileCount} files")
    }

    private suspend fun download(url: String, output: File, info: RepositoryInfo) {
        val context = kotlin.coroutines.coroutineContext
        val request = Request.Builder().url(url).header("User-Agent", USER_AGENT).build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
            val body = response.body
            val expected = body.contentLength()
            if (expected > MAX_DOWNLOAD_BYTES) throw IOException("The download is too large")
            if (expected > cacheDir.usableSpace) throw IOException("Not enough free space")

            var total = 0L
            var lastUpdate = 0L
            val buffer = ByteArray(64 * 1024)
            body.byteStream().use { input ->
                output.outputStream().use { file ->
                    while (true) {
                        context.ensureActive()
                        val read = input.read(buffer)
                        if (read < 0) break
                        total += read
                        if (total > MAX_DOWNLOAD_BYTES) {
                            throw IOException("The download is too large")
                        }
                        file.write(buffer, 0, read)

                        val now = System.nanoTime()
                        if (now - lastUpdate > PROGRESS_INTERVAL_NS) {
                            lastUpdate = now
                            val progress =
                                if (expected > 0) total.toFloat() / expected.toFloat() else null
                            RepoDownloadManager.updateState(
                                info,
                                RepoState(DownloadState.DOWNLOADING, progress),
                            )
                            notifyProgress(info, progress)
                        }
                    }
                }
            }
            if (total < MIN_DOWNLOAD_BYTES) throw IOException("The download is incomplete")
            RepoDownloadManager.log("Received ${RepoDownloadManager.formatMegabytes(total)}")
        }
    }

    private fun notifyProgress(info: RepositoryInfo, progress: Float?) =
        NotificationHelper.updateDownloadNotification(this, info.title, progress)

    private fun acquireWakeLock() {
        if (wakeLock?.isHeld == true) return
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "AntiRemote:DatabaseDownload",
        ).apply { acquire(TimeUnit.MINUTES.toMillis(30)) }
    }

    private fun stopIfIdle() {
        if (jobs.values.any { it.isActive }) return
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    /** Android limits how long a data sync may run in the background. */
    override fun onTimeout(startId: Int, fgsType: Int) {
        jobs.values.forEach { it.cancel() }
        stopSelf()
    }

    override fun onDestroy() {
        scope.cancel()
        wakeLock?.takeIf { it.isHeld }?.release()
        super.onDestroy()
    }

    companion object {
        private const val ACTION_START_DOWNLOAD = "ACTION_START_DOWNLOAD"
        private const val ACTION_STOP_DOWNLOAD = "ACTION_STOP_DOWNLOAD"
        private const val EXTRA_DIRECTORY = "EXTRA_DIRECTORY"
        private const val MAX_DOWNLOAD_BYTES = 1_000_000_000L
        private const val MIN_DOWNLOAD_BYTES = 10 * 1024L
        private const val PROGRESS_INTERVAL_NS = 300_000_000L
        internal const val USER_AGENT = "Anti-Remote/${BuildConfig.VERSION_NAME}"

        fun download(context: Context, info: RepositoryInfo) = ContextCompat.startForegroundService(
            context,
            intent(context, ACTION_START_DOWNLOAD, info),
        )

        fun cancel(context: Context, info: RepositoryInfo) {
            context.startService(intent(context, ACTION_STOP_DOWNLOAD, info))
        }

        private fun intent(context: Context, action: String, info: RepositoryInfo) =
            Intent(context, RepoDownloadService::class.java)
                .setAction(action)
                .putExtra(EXTRA_DIRECTORY, info.directoryName)
    }
}
