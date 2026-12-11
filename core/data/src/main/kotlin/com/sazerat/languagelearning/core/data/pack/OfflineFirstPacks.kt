package com.sazerat.languagelearning.core.data.pack

import com.sazerat.languagelearning.core.data.database.DownloadedPackDao
import com.sazerat.languagelearning.core.data.database.DownloadedPackEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn

/**
 * The packs the screens read (offline first, M2).
 *
 * The screens never call the network. They read Room (the source of truth); the network only fills
 * Room in the background (`ContentSyncWorker` in :app). For each language:
 * - the pack downloaded into Room, when there is one;
 * - otherwise the pack bundled in the APK, so the very first launch works without network.
 * Only the languages bundled in the APK are shown (the same three as on the server).
 *
 * `combine` = whenever one of the two sources changes, run the block again with the latest value of
 * each and emit the result (a bit like `CombineLatest` in C# Rx). After a download, Room emits
 * again, so the Library shows the new texts without restarting the app.
 */
class OfflineFirstPacks(bundled: BundledPacks, downloadedPackDao: DownloadedPackDao) {
    private val combined: Flow<List<ContentPack>> =
        combine(bundled.all, downloadedPackDao.observeAll()) { bundledPacks, downloadedRows ->
            choosePacks(bundledPacks, downloadedRows)
        }

    /** What the content repositories read. Parsing JSON takes a moment: done off the UI thread. */
    val all: Flow<List<ContentPack>> = combined.flowOn(Dispatchers.Default)

    private fun choosePacks(bundledPacks: List<ContentPack>, downloadedRows: List<DownloadedPackEntity>): List<ContentPack> {
        val result = mutableListOf<ContentPack>()
        for (bundledPack in bundledPacks) {
            val row = downloadedRows.find { it.languageCode == bundledPack.languageCode }
            if (row != null && row.version >= bundledPack.version) {
                result.add(ContentPackParser.parse(row.json))
            } else {
                // Nothing downloaded yet, or the APK is more recent than the download.
                result.add(bundledPack)
            }
        }
        return result
    }
}
