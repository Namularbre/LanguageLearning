plugins {
    alias(libs.plugins.languagelearning.android.feature)
}

android {
    namespace = "com.sazerat.languagelearning.feature.settings"
}

dependencies {
    // M2: asks for the notification permission (NotificationPermissionCard.kt).
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
}
