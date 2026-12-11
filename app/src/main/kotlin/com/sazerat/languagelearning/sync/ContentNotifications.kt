package com.sazerat.languagelearning.sync

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.sazerat.languagelearning.MainActivity
import com.sazerat.languagelearning.R

/**
 * The "new texts downloaded" notification, shown by [ContentSyncWorker]. It is the reason the app asks
 * for the POST_NOTIFICATIONS permission (Settings screen, feature/settings/NotificationPermissionCard.kt).
 */
object ContentNotifications {
    private const val CHANNEL_ID = "new-content"
    private const val NOTIFICATION_ID = 1

    /**
     * Android groups notifications in "channels" that the user can turn off one by one.
     * Creating a channel that already exists does nothing, so this is safe at every start.
     */
    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_new_content),
            NotificationManager.IMPORTANCE_DEFAULT,
        )
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    fun showNewContent(context: Context) {
        // Without the permission, Android would drop the notification anyway: check first, and do
        // nothing if the user refused. The app keeps working, the new texts are in the Library.
        val permission = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
        if (permission != PackageManager.PERMISSION_GRANTED) {
            return
        }

        // Tapping the notification opens the app.
        val openApp = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(context, 0, openApp, PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle(context.getString(R.string.notification_new_content_title))
            .setContentText(context.getString(R.string.notification_new_content_text))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }
}
