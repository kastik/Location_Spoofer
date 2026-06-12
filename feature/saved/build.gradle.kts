plugins {
    alias(libs.plugins.kastik.library.feature)
    alias(libs.plugins.kastik.hilt)
}

android {
    namespace = "com.kastik.location.spoofer.saved"
}

dependencies {
    implementation(project(":core:domain"))
    implementation(project(":core:ui"))

    implementation(libs.google.maps.utils)
    implementation(libs.google.maps.compose)
}