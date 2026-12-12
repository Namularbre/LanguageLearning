package com.sazerat.languagelearning.reminder

import android.content.Context
import com.sazerat.languagelearning.core.domain.repository.ReminderScheduler

/**
 * The real [ReminderScheduler]: plans the reminder with WorkManager (DailyReminder). Given to the
 * Settings screen by Hilt (di/ReminderModule.kt).
 */
class WorkManagerReminderScheduler(private val context: Context) : ReminderScheduler {
    override fun scheduleDailyReminder(hour: Int) {
        DailyReminder.reschedule(context, hour)
    }
}
