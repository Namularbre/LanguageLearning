package com.sazerat.languagelearning.reminder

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
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import com.sazerat.languagelearning.MainActivity
import com.sazerat.languagelearning.R
import com.sazerat.languagelearning.core.domain.model.UserPreferences
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

/**
 * The daily reminder: once a day, at the hour chosen in Settings (7 pm by default), a notification
 * "Time for your daily practice". It is the reason the app asks for the POST_NOTIFICATIONS permission (Settings screen,
 * feature/settings/NotificationPermissionCard.kt). Without the permission, nothing is shown and the
 * app works the same.
 *
 * WorkManager runs [ReminderWorker] once a day, even when the app is closed.
 */
object DailyReminder {
    private const val WORK_NAME = "daily-reminder"
    private const val CHANNEL_ID = "daily-reminder"
    private const val NOTIFICATION_ID = 1

    /**
     * Called once at app start (LanguageLearningApplication). KEEP = if the reminder is already
     * planned (maybe at an hour chosen in Settings), leave it as it is; otherwise plan it at 7 pm.
     */
    fun schedule(context: Context) {
        createChannel(context)
        enqueue(context, UserPreferences.DEFAULT_REMINDER_HOUR, ExistingPeriodicWorkPolicy.KEEP)
    }

    /** Called when the learner picks another hour in Settings: replaces the planned reminder. */
    fun reschedule(context: Context, hour: Int) {
        enqueue(context, hour, ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE)
    }

    private fun enqueue(context: Context, hour: Int, policy: ExistingPeriodicWorkPolicy) {
        // Every day; the first time at the next [hour] o'clock, so it always comes at about the
        // same time. Android may shift it by a few minutes to save battery.
        val request = PeriodicWorkRequest.Builder(ReminderWorker::class.java, 1, TimeUnit.DAYS)
            .setInitialDelay(minutesUntil(hour), TimeUnit.MINUTES)
            .build()

        // "Unique" work: there is only ever one reminder planned, whatever the number of calls.
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(WORK_NAME, policy, request)
    }

    /** Minutes from now until the next [hour]:00 (today if it is still to come, otherwise tomorrow). */
    private fun minutesUntil(hour: Int): Long {
        val now = LocalDateTime.now()
        var next = now.toLocalDate().atTime(LocalTime.of(hour, 0))
        if (!next.isAfter(now)) {
            next = next.plusDays(1)
        }
        return Duration.between(now, next).toMinutes()
    }

    /**
     * Android groups notifications in "channels" that the user can turn off one by one.
     * Creating a channel that already exists does nothing, so this is safe at every start.
     */
    private fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_reminder),
            NotificationManager.IMPORTANCE_DEFAULT,
        )
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    /** Shows the reminder. Called by [ReminderWorker]. */
    fun show(context: Context) {
        // Without the permission, Android would drop the notification anyway: check first, and do
        // nothing if the user refused.
        val permission = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
        if (permission != PackageManager.PERMISSION_GRANTED) {
            return
        }

        // Tapping the notification opens the app.
        val openApp = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(context, 0, openApp, PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(context.getString(R.string.notification_reminder_title))
            .setContentText(context.getString(R.string.notification_reminder_text))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }
}
