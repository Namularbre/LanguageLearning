package com.sazerat.languagelearning.core.domain.repository

/**
 * Plans the daily reminder notification. An interface, so the Settings screen can move the reminder
 * without knowing WorkManager: :app gives the real implementation (reminder/WorkManagerReminderScheduler.kt).
 */
public interface ReminderScheduler {
    /** Shows the reminder every day at [hour] o'clock (0 to 23), replacing the previous plan. */
    public fun scheduleDailyReminder(hour: Int)
}
