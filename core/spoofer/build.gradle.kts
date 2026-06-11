plugins {
    alias(libs.plugins.kastik.library)
    alias(libs.plugins.kastik.hilt)
}

android {
    namespace = "com.kastik.locationspoofer.spoofer"
}

dependencies {
    implementation(project(":core:domain"))

    implementation(libs.google.maps.utils)
}