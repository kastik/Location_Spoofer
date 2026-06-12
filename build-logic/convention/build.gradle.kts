plugins {
    `kotlin-dsl`
}

group = "com.kastik.buildlogic.conventions"

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.gradlePlugin)
    compileOnly(libs.secrets.gradlePlugin)
}

gradlePlugin {
    plugins {

        create("androidApplication") {
            id = "com.kastik.application"
            implementationClass =
                "com.kastik.buildlogic.conventions.application.AndroidApplicationConventionPlugin"
        }

        create("androidLibrary") {
            id = "com.kastik.library"
            implementationClass =
                "com.kastik.buildlogic.conventions.library.AndroidLibraryConventionPlugin"
        }

        create("androidLibraryCompose") {
            id = "com.kastik.library.compose"
            implementationClass =
                "com.kastik.buildlogic.conventions.library.AndroidLibraryComposeConventionPlugin"
        }
        create("androidFeatureLibrary") {
            id = "com.kastik.library.feature"
            implementationClass =
                "com.kastik.buildlogic.conventions.feature.FeatureConventionPlugin"
        }

        create("hilt") {
            id = "com.kastik.hilt"
            implementationClass =
                "com.kastik.buildlogic.conventions.hilt.AndroidHiltConventionPlugin"
        }

        create("jvmLibrary") {
            id = "com.kastik.jvm.library"
            implementationClass =
                "com.kastik.buildlogic.conventions.library.JvmLibraryConventionPlugin"
        }
    }
}