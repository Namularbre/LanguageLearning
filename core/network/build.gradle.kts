plugins {
    alias(libs.plugins.languagelearning.android.library)
}

android {
    namespace = "com.sazerat.languagelearning.core.network"
}

dependencies {
    // api: :app builds the Retrofit object (di/NetworkModule.kt), so it needs to see Retrofit's types.
    api(libs.retrofit)
    api(libs.retrofit.converter.scalars)
}
