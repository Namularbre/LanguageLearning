package com.sazerat.languagelearning.di

import android.content.Context
import com.sazerat.languagelearning.core.data.SystemClock
import com.sazerat.languagelearning.core.data.database.DownloadedPackDao
import com.sazerat.languagelearning.core.data.database.LanguageLearningDatabase
import com.sazerat.languagelearning.core.data.repository.DataStoreUserPreferencesRepository
import com.sazerat.languagelearning.core.data.pack.DownloadedPacks
import com.sazerat.languagelearning.core.data.repository.InMemoryPronunciationRepository
import com.sazerat.languagelearning.core.data.repository.PackLessonRepository
import com.sazerat.languagelearning.core.data.repository.PackLexiconRepository
import com.sazerat.languagelearning.core.data.repository.PackTextRepository
import com.sazerat.languagelearning.core.data.repository.RoomReadingLogRepository
import com.sazerat.languagelearning.core.data.repository.RoomReviewRepository
import com.sazerat.languagelearning.core.data.repository.RoomWordStatusRepository
import com.sazerat.languagelearning.core.data.repository.userPreferencesDataStore
import com.sazerat.languagelearning.core.domain.model.Clock
import com.sazerat.languagelearning.core.domain.repository.LessonRepository
import com.sazerat.languagelearning.core.domain.repository.LexiconRepository
import com.sazerat.languagelearning.core.domain.repository.PronunciationRepository
import com.sazerat.languagelearning.core.domain.repository.ReadingLogRepository
import com.sazerat.languagelearning.core.domain.repository.ReviewRepository
import com.sazerat.languagelearning.core.domain.repository.TextRepository
import com.sazerat.languagelearning.core.domain.repository.UserPreferencesRepository
import com.sazerat.languagelearning.core.domain.repository.WordStatusRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Chooses which implementation backs each repository interface. Only `:app` does this (spec §11.1).
 * Texts, lexicon and lessons come from the language packs downloaded into Room (DownloadedPacks, M2);
 * pronunciation exercises
 * are still in-memory samples. The learner's progress is in Room and the preferences in DataStore.
 */
@Module
@InstallIn(SingletonComponent::class)
object DataModule {
    @Provides
    @Singleton
    fun provideClock(): Clock = SystemClock()

    // Singleton: one connection pool for the whole app, and Room's Flows only see writes made
    // through the same instance.
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): LanguageLearningDatabase = LanguageLearningDatabase.create(context)

    @Provides
    @Singleton
    fun providePronunciationRepository(): PronunciationRepository = InMemoryPronunciationRepository()

    // Used by ContentSyncWorker to store the downloaded packs.
    @Provides
    fun provideDownloadedPackDao(database: LanguageLearningDatabase): DownloadedPackDao = database.downloadedPackDao()

    // M2, offline first: the screens read only Room, filled by ContentSyncWorker.
    // The three repositories below did not change: they only receive another Flow of packs.
    @Provides
    @Singleton
    fun provideDownloadedPacks(downloadedPackDao: DownloadedPackDao): DownloadedPacks = DownloadedPacks(downloadedPackDao)

    @Provides
    @Singleton
    fun provideLessonRepository(packs: DownloadedPacks): LessonRepository = PackLessonRepository(packs.all)

    @Provides
    @Singleton
    fun provideTextRepository(packs: DownloadedPacks): TextRepository = PackTextRepository(packs.all)

    @Provides
    @Singleton
    fun provideLexiconRepository(packs: DownloadedPacks): LexiconRepository = PackLexiconRepository(packs.all)

    @Provides
    @Singleton
    fun provideWordStatusRepository(database: LanguageLearningDatabase, clock: Clock): WordStatusRepository =
        RoomWordStatusRepository(database.wordStatusDao(), clock)

    @Provides
    @Singleton
    fun provideReviewRepository(database: LanguageLearningDatabase): ReviewRepository = RoomReviewRepository(database.reviewDao())

    @Provides
    @Singleton
    fun provideReadingLogRepository(database: LanguageLearningDatabase): ReadingLogRepository =
        RoomReadingLogRepository(database.readingLogDao())

    @Provides
    @Singleton
    fun provideUserPreferencesRepository(@ApplicationContext context: Context): UserPreferencesRepository =
        DataStoreUserPreferencesRepository(context.userPreferencesDataStore)
}
