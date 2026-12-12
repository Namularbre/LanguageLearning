package com.sazerat.languagelearning

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.sazerat.languagelearning.core.data.database.DownloadedPackDao
import com.sazerat.languagelearning.reminder.DailyReminder
import com.sazerat.languagelearning.sync.ContentSync
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * `Configuration.Provider`: WorkManager asks the app how to create its workers. We hand it Hilt's
 * factory, so `ContentSyncWorker` gets its dependencies injected. For this, the default WorkManager
 * start-up is switched off in AndroidManifest.xml.
 */
@HiltAndroidApp
class LanguageLearningApplication : Application(), Configuration.Provider {
    // Filled by Hilt before onCreate() runs. `lateinit` = "not null, but set after the constructor".
    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var packDao: DownloadedPackDao

    // Coroutines that live as long as the app process (C#: a background Task not tied to a page).
    // IO = threads made for disk and network work, so the Room query never blocks the screen.
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()

    override fun onCreate() {
        super.onCreate()
        ContentSync.schedule(this)
        // First launch: Room is empty, so download the packs now instead of waiting.
        appScope.launch {
            if (packDao.count() == 0) {
                ContentSync.syncNow(this@LanguageLearningApplication)
            }
        }
        DailyReminder.schedule(this)
    }
}
