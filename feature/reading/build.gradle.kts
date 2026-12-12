plugins {
    alias(libs.plugins.languagelearning.android.feature)
}

android {
    namespace = "com.sazerat.languagelearning.feature.reading"
}

dependencies {
    implementation(projects.speech.api)
    // M2: cover images of the texts (library/TextCover.kt).
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    testImplementation(projects.speech.fake)
}
