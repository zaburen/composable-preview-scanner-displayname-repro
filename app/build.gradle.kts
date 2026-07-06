plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.example.previewdisplayname"
    compileSdk = 35

    defaultConfig {
        minSdk = 23
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

// Default: the latest release from Maven Central, which exhibits the bug.
//
// -Pfixed: resolve a patched scanner instead. By default that is the JitPack build of the
//          fix commit on the fork; pass -PfixedCoordinates=... to override, e.g. with the
//          coordinates produced by `./gradlew publishToMavenLocal` in a local clone of the
//          patched scanner (see README).
val scannerCoordinates: String =
    if (project.hasProperty("fixed")) {
        project.findProperty("fixedCoordinates")?.toString()
            ?: "com.github.zaburen.ComposablePreviewScanner:android:10b2f9015b"
    } else {
        "io.github.sergio-sastre.ComposablePreviewScanner:android:0.9.0"
    }

dependencies {
    implementation(platform("androidx.compose:compose-bom:2026.04.01"))
    implementation("androidx.compose.runtime:runtime")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui-tooling-preview")

    testImplementation("junit:junit:4.13.2")
    testImplementation(scannerCoordinates)
}
