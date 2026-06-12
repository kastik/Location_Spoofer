import java.util.Properties

plugins {
    alias(libs.plugins.kastik.application)
    alias(libs.plugins.kastik.hilt)
}

android {

    namespace = "com.kastik.locationspoofer"

    val keystoreFile = layout.projectDirectory.file("keystore.config")

    signingConfigs {
        signingConfigs {
            maybeCreate("release").apply {
                if (keystoreFile.asFile.exists()) {
                    val props = Properties().apply {
                        keystoreFile.asFile.inputStream().use { load(it) }
                    }
                    storeFile = file(props.getProperty("releaseKeystoreFile"))
                    storePassword = props.getProperty("releaseStorePassword")
                    keyAlias = props.getProperty("releaseKeyAlias")
                    keyPassword = props.getProperty("releaseKeyPassword")
                } else {
                    println("keystore.config not found.")
                }
            }
        }
    }

    defaultConfig {
        versionCode = 2
        versionName = "1.0"
        applicationId = "com.kastik.locationspoofer"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")

            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )

        }

        debug {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("debug")
            applicationIdSuffix = ".debug"
        }

    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            excludes += "/META-INF/INDEX.LIST"
            excludes += "**/*.proto"
        }
    }

}

dependencies {
    implementation(project(":core:data"))
    implementation(project(":core:ui"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:domain"))
    implementation(project(":feature:map"))
    implementation(project(":feature:saved"))
    implementation(project(":feature:settings"))
    implementation(project(":core:spoofer"))
}