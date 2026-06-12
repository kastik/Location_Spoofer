plugins {
    alias(libs.plugins.kastik.library.compose)
}

android {
    namespace = "com.kastik.locationspoofer.designsystem"
}

dependencies {
    implementation(project(":core:domain"))
}