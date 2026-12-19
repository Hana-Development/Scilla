pluginManagement {
    repositories {
        maven("https://repo.hanayori.org/releases")
        gradlePluginPortal()
        mavenCentral()
    }
}

rootProject.name = "Scilla"
include(":api")
include(":canvas")
include(":paper")
