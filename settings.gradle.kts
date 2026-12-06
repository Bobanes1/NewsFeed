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

rootProject.name = "NewsFeed"
include(":desktop")

// Mit -PdesktopOnly=true wird das Android-Modul ausgelassen (Desktop-Builds ohne Android SDK).
if (providers.gradleProperty("desktopOnly").orNull != "true") {
    include(":app")
}
