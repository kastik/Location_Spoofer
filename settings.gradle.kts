pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}


rootProject.name = "Location Spoofer"
include(":app")
//include(":baselineprofile")
include(":core:datastore-proto")
include(":core:domain")
include(":core:data")
include(":core:ui")
include(":feature:map")
include(":feature:saved")
include(":feature:settings")
include(":core:datastore")
include(":core:network")
include(":core:network-proto")
include(":core:designsystem")
include(":core:spoofer")
include(":core:location")
include(":core:common")
