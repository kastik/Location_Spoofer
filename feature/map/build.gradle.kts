plugins {
    alias(libs.plugins.kastik.library.feature)
    alias(libs.plugins.kastik.hilt)
}

android {
    namespace = "com.kastik.locationspoofer.map"
}

dependencies {
    implementation(project(":core:ui"))
    implementation(project(":core:common"))
    implementation(project(":core:domain"))

    implementation(libs.google.maps.utils)
    implementation(libs.google.maps.compose)
    implementation(libs.google.accompanist.permissions)
}