plugins {
    alias(libs.plugins.kastik.library)
    alias(libs.plugins.kastik.hilt)
}

android {
    namespace = "com.kastik.locationspoofer.location"
}

dependencies {
    implementation(libs.google.android.play.services.location)
}