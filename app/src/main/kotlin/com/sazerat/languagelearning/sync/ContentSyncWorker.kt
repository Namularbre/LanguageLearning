package com.sazerat.languagelearning.sync

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.sazerat.languagelearning.core.data.database.DownloadedPackDao
import com.sazerat.languagelearning.core.data.database.DownloadedPackEntity
import com.sazerat.languagelearning.core.data.pack.ContentPack
import com.sazerat.languagelearning.core.data.pack.ContentPackParser
import com.sazerat.languagelearning.core.network.ContentApi
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import retrofit2.HttpException
import java.io.IOException

/**
 * Background job of the offline-first sync (M2): downloads the language packs with Retrofit and
 * stores the newer ones in Room. The screens only read Room, so they work the same with or without
 * network; they just show the new texts once this job has run.
 *
 * WorkManager runs it (see `ContentSync.schedule`): only when there is network, again if the phone
 * restarts, and again later if it fails (C#: a bit like a Hangfire recurring job).
 *
 * `@HiltWorker` + `@AssistedInject`: Hilt passes [contentApi] and [packDao] like any constructor
 * injection; the two `@Assisted` parameters are given by WorkManager itself when it starts the job.
 */
@HiltWorker
class ContentSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val contentApi: ContentApi,
    private val packDao: DownloadedPackDao,
) : CoroutineWorker(context, params) {

    /** `suspend` = may wait for the network without blocking a thread (C#: `async Task<Result>`). */
    override suspend fun doWork(): Result {
        try {
            var updatedLanguages = 0
            for (languageCode in LANGUAGES) {
                if (downloadIfNewer(languageCode)) {
                    updatedLanguages++
                }
            }
            Log.i(TAG, "Sync done, $updatedLanguages language pack(s) updated")
            if (updatedLanguages > 0) {
                // Only if the user allowed notifications (checked inside).
                ContentNotifications.showNewContent(applicationContext)
            }
            return Result.success()
        } catch (e: IOException) {
            // No network, timeout...: WorkManager will try again later (with a growing delay).
            Log.w(TAG, "Sync failed, will retry", e)
            return Result.retry()
        } catch (e: HttpException) {
            // The server answered with an error (404, 500...): try again later too.
            Log.w(TAG, "Server error ${e.code()}, will retry", e)
            return Result.retry()
        }
    }

    /** Downloads the pack of one language; returns `true` when Room got a newer version. */
    private suspend fun downloadIfNewer(languageCode: String): Boolean {
        val json = contentApi.downloadPack(languageCode)

        val pack: ContentPack
        try {
            pack = ContentPackParser.parse(json)
        } catch (e: IllegalArgumentException) {
            // Broken JSON, or a format this version of the app cannot read: keep what we have.
            Log.w(TAG, "Pack $languageCode ignored: ${e.message}")
            return false
        }

        val storedVersion = packDao.getVersion(languageCode)
        if (storedVersion != null && storedVersion >= pack.version) {
            return false // Already up to date: nothing to write.
        }
        packDao.upsert(DownloadedPackEntity(languageCode = languageCode, version = pack.version, json = json))
        return true
    }

    companion object {
        private const val TAG = "ContentSync"

        /** Languages to download: one file per language on the server (`packs/<code>.json`). */
        val LANGUAGES = listOf("ro-RO", "en-GB", "fr-FR")
    }
}
