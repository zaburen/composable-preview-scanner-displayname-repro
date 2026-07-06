pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        // For resolving the patched scanner built from a fork branch (see README)
        maven(url = "https://jitpack.io")
        // For verifying a locally built patched scanner (./gradlew publishToMavenLocal)
        mavenLocal()
    }
}

rootProject.name = "composable-preview-scanner-displayname-repro"
include(":app")
