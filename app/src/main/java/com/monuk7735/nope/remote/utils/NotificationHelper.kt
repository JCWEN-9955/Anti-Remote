package com.monuk7735.nope.remote.utils

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.monuk7735.nope.remote.R
import com.monuk7735.nope.remote.SettingsActivity
import com.monuk7735.nope.remote.integrated.SettingsStore
import com.monuk7735.nope.remote.integrated.resolveAppLanguage
import com.monuk7735.nope.remote.ui.Str
import kotlin.math.roundToInt

object NotificationHelper {

    private const val CHANNEL_ID_DOWNLOAD = "RepoDownloadChannel"
    const val NOTIFICATION_ID_DOWNLOAD = 12345

    /** [progress] is between 0 and 1, or null while it is unknown. */
    fun createDownloadNotification(
        context: Context,
        name: String,
        progress: Float?,
    ): Notification {
        val lang = resolveAppLanguage(SettingsStore.get(context).settings.value.appLanguage)
        val title = Str.downloadingDatabase.of(lang)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID_DOWNLOAD,
                    title,
                    NotificationManager.IMPORTANCE_LOW,
                ),
            )
        }
        val openSettings = PendingIntent.getActivity(
            context,
            0,
            Intent(context, SettingsActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        return NotificationCompat.Builder(context, CHANNEL_ID_DOWNLOAD)
            .setContentTitle(title)
            .setContentText(name)
            .setSmallIcon(R.drawable.ic_ir_remote)
            .setContentIntent(openSettings)
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setProgress(100, ((progress ?: 0f) * 100).roundToInt(), progress == null)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()
    }

    fun updateDownloadNotification(context: Context, name: String, progress: Float?) {
        val isAllowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        if (!isAllowed) return
        NotificationManagerCompat.from(context).notify(
            NOTIFICATION_ID_DOWNLOAD,
            createDownloadNotification(context, name, progress),
        )
    }
}
