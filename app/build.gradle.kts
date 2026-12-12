plugins {
    alias(libs.plugins.languagelearning.android.application)
    alias(libs.plugins.languagelearning.android.compose)
    alias(libs.plugins.languagelearning.hilt)
}

android {
    namespace = "com.sazerat.languagelearning"

    defaultConfig {
        applicationId = "com.sazerat.languagelearning"
        versionCode = 1
        versionName = "0.1.0"
    }

    // Lists the app's languages (from the values-* folders) so Android 13+ offers a per-app
    // language choice in the system settings. Default language: res/resources.properties.
    androidResources {
        generateLocaleConfig = true
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
}

dependencies {
    // Only :app sees implementations and binds them with Hilt (spec §11.1).
    implementation(projects.core.domain)
    implementation(projects.core.data)
    implementation(projects.core.network)
    implementation(projects.core.ui)
    implementation(projects.speech.android)

    implementation(projects.feature.pronunciation)
    implementation(projects.feature.grammar)
    implementation(projects.feature.reading)
    implementation(projects.feature.session)
    implementation(projects.feature.srs)
    implementation(projects.feature.settings)
    implementation(projects.feature.dashboard)
    implementation(projects.feature.onboarding)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    // M2: offline-first sync of the packs (sync/ContentSyncWorker.kt).
    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.hilt.work)
    ksp(libs.androidx.hilt.compiler)
}
