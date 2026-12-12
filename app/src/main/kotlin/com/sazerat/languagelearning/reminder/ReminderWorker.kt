package com.sazerat.languagelearning.reminder

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters

/**
 * The job WorkManager runs once a day for the reminder (planned in [DailyReminder.schedule]).
 * A plain `Worker`: showing a notification is quick and needs no network nor injected dependency.
 */
class ReminderWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        DailyReminder.show(applicationContext)
        return Result.success()
    }
}
