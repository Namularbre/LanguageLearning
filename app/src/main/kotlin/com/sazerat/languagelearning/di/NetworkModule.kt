package com.sazerat.languagelearning.di

import com.sazerat.languagelearning.core.network.ContentApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.scalars.ScalarsConverterFactory
import javax.inject.Singleton

/**
 * Builds the Retrofit client (the remote tier). Hilt gives the same [ContentApi] to whoever asks for
 * one (C#: `services.AddSingleton<IContentApi>(...)`).
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    /**
     * Where the packs are downloaded from. Must end with "/".
     * To use another server (e.g. the FastAPI of the content project), change only this line.
     */
    private const val CONTENT_BASE_URL =
        "https://raw.githubusercontent.com/Namularbre/languagelearningcontentgeneration/master/"

    @Provides
    @Singleton
    fun provideContentApi(): ContentApi {
        val retrofit = Retrofit.Builder()
            .baseUrl(CONTENT_BASE_URL)
            // The body is kept as plain text: the JSON is parsed later by ContentPackParser.
            .addConverterFactory(ScalarsConverterFactory.create())
            .build()
        // Retrofit creates the class that implements the interface.
        return retrofit.create(ContentApi::class.java)
    }
}
