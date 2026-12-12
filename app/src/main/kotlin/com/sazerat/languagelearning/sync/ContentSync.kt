package com.sazerat.languagelearning.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/** Plans the content sync with WorkManager. Called once at app start (LanguageLearningApplication). */
object ContentSync {
    private const val WORK_NAME = "content-sync"

    fun schedule(context: Context) {
        // Only run on wifi (an "unmetered" network): never uses the learner's mobile data.
        // No battery constraint: the download is small and runs at most once a day.
        // Android itself groups background jobs to save battery (Doze), even when the app is closed.
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.UNMETERED)
            .build()

        // Once a day. The first run happens as soon as the constraints are met, i.e. at the first
        // launch on wifi. On failure (Result.retry), wait 1 min, then 2, 4... (exponential).
        val request = PeriodicWorkRequest.Builder(ContentSyncWorker::class.java, 1, TimeUnit.DAYS)
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 1, TimeUnit.MINUTES)
            .build()

        // "Unique" work: calling this at every start does not stack up jobs. KEEP = if the job is
        // already planned, leave it as it is.
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
    }
}
