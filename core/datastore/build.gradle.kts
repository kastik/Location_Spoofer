plugins {
    alias(libs.plugins.kastik.library)
    alias(libs.plugins.kastik.hilt)
}

android {
    namespace = "com.kastik.locationspoofer.datastore"
}

dependencies {
    api(project(":core:datastore-proto"))
    implementation(project(":core:domain"))
    implementation(project(":core:common"))


    implementation(libs.androidx.datastore)
    implementation(libs.androidx.datastore.preferences)


}