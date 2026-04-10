pluginManagement {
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
rootProject.name = "MediaNexus"
include(":app")
include(":core")
include(":domain")
include(":feature-scanner")
include(":feature-organizer")
include(":feature-viewer")
