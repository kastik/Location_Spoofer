package com.kastik.buildlogic.conventions.extensions

import com.google.android.libraries.mapsplatform.secrets_gradle_plugin.SecretsPluginExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

fun Project.configureSecrets() {
    pluginManager.apply("com.google.android.libraries.mapsplatform.secrets-gradle-plugin")

    extensions.configure<SecretsPluginExtension> {
        propertiesFileName = "secrets.properties"
        defaultPropertiesFileName = "defaults.properties"
    }
}