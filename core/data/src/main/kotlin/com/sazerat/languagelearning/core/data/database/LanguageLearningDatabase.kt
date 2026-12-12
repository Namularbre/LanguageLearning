package com.sazerat.languagelearning.core.data.database

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        WordStatusEntity::class,
        ReviewCardEntity::class,
        ReviewLogEntity::class,
        ReadingLogEntity::class,
        DownloadedPackEntity::class,
    ],
    // Version 2 (M2) adds the table `downloaded_pack`.
    version = 2,
    // Room writes the migration 1 -> 2 itself (it compares schemas/1.json and 2.json): adding a
    // table needs no hand-written SQL. The learner's progress is kept when the app is updated.
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
abstract class LanguageLearningDatabase : RoomDatabase() {
    abstract fun wordStatusDao(): WordStatusDao

    abstract fun reviewDao(): ReviewDao

    abstract fun readingLogDao(): ReadingLogDao

    abstract fun downloadedPackDao(): DownloadedPackDao

    companion object {
        fun create(context: Context): LanguageLearningDatabase =
            Room.databaseBuilder(context, LanguageLearningDatabase::class.java, "language-learning.db").build()
    }
}
