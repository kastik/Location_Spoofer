plugins {
    alias(libs.plugins.kastik.library.compose)
    alias(libs.plugins.kastik.hilt)
}

android {
    namespace = "com.kastik.ui"
}

dependencies {
    api(project(":core:designsystem"))
    implementation(project(":core:domain"))

    implementation(libs.google.maps.utils)
    implementation(libs.google.maps.compose)
}