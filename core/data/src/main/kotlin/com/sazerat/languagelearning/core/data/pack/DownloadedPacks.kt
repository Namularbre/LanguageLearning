package com.sazerat.languagelearning.core.data.pack

import com.sazerat.languagelearning.core.data.database.DownloadedPackDao
import com.sazerat.languagelearning.core.data.database.DownloadedPackEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

/**
 * The packs the screens read: only the ones stored in Room (offline first, M2).
 *
 * Room is the single source of truth. The network only fills it, in the background
 * (`ContentSyncWorker` in :app). The APK ships no content: until the first download, this list is
 * empty and the Library asks the learner to connect to the internet.
 *
 * `map` = each time Room emits a new list of rows, turn it into a list of packs (C# LINQ: `Select`).
 * After a download Room emits again, so the Library shows the new texts without restarting the app.
 */
class DownloadedPacks(downloadedPackDao: DownloadedPackDao) {
    private val parsed: Flow<List<ContentPack>> = downloadedPackDao.observeAll().map { rows -> parseAll(rows) }

    /** What the content repositories read. Parsing JSON takes a moment: done off the UI thread. */
    val all: Flow<List<ContentPack>> = parsed.flowOn(Dispatchers.Default)

    private fun parseAll(rows: List<DownloadedPackEntity>): List<ContentPack> {
        val packs = mutableListOf<ContentPack>()
        for (row in rows) {
            // The worker only stores packs it could read, so parsing cannot fail here.
            packs.add(ContentPackParser.parse(row.json))
        }
        return packs
    }
}
