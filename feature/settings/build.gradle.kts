plugins {
    alias(libs.plugins.kastik.library.feature)
    alias(libs.plugins.kastik.hilt)
}

android {
    namespace = "com.kastik.locationspoofer.settings"
}

dependencies {
    implementation(project(":core:domain"))
    implementation(project(":core:ui"))
}