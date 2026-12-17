package com.sazerat.languagelearning.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.OutOfQuotaPolicy
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/** Plans the content sync with WorkManager. Called once at app start (LanguageLearningApplication). */
object ContentSync {
    private const val WORK_NAME = "content-sync"
    private const val FIRST_SYNC_WORK_NAME = "content-sync-now"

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

    /**
     * Downloads the packs right now, once. Used at the first launch, when Room is still empty:
     * without it, the learner could wait for Android to pick a moment for the daily sync.
     * Still wifi only. "Expedited" = Android runs it as soon as possible; if the app has no
     * expedited quota left, it simply runs as normal work.
     */
    fun syncNow(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.UNMETERED)
            .build()

        val request = OneTimeWorkRequest.Builder(ContentSyncWorker::class.java)
            .setConstraints(constraints)
            .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 1, TimeUnit.MINUTES)
            .build()

        // KEEP: if this download is already waiting (no wifi yet), do not add a second one.
        WorkManager.getInstance(context)
            .enqueueUniqueWork(FIRST_SYNC_WORK_NAME, ExistingWorkPolicy.KEEP, request)
    }
}
