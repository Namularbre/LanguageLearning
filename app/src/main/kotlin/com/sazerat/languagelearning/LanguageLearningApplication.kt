package com.sazerat.languagelearning

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.sazerat.languagelearning.sync.ContentNotifications
import com.sazerat.languagelearning.sync.ContentSync
import dagger.hilt.android.HiltAndroidApp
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

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()

    override fun onCreate() {
        super.onCreate()
        ContentNotifications.createChannel(this)
        ContentSync.schedule(this)
    }
}
