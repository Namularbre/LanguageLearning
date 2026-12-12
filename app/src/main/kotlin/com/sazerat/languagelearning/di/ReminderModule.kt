package com.sazerat.languagelearning.di

import android.content.Context
import com.sazerat.languagelearning.core.domain.repository.ReminderScheduler
import com.sazerat.languagelearning.reminder.WorkManagerReminderScheduler
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent

/** The daily reminder (M2). C#: `services.AddSingleton<IReminderScheduler, WorkManagerReminderScheduler>()`. */
@Module
@InstallIn(SingletonComponent::class)
object ReminderModule {
    @Provides
    fun provideReminderScheduler(@ApplicationContext context: Context): ReminderScheduler =
        WorkManagerReminderScheduler(context)
}
