import com.android.build.api.variant.BuildConfigField

plugins {
    alias(libs.plugins.kastik.library)
    alias(libs.plugins.kastik.hilt)
}

android {
    namespace = "com.kastik.locationspoofer.network"
}

dependencies {
    implementation(libs.grpc.okhttp)
    api(project(":core:network-proto"))
    implementation(project(":core:common"))
}