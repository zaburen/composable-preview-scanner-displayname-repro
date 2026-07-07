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

// Default: 0.9.0, the release that exhibits the bug.
//
// -Pfixed: resolve 0.9.1 instead — the release containing the fix (sergio-sastre/
//          ComposablePreviewScanner#136). Pass -PfixedCoordinates=... to override, e.g. with a
//          JitPack commit build or the coordinates produced by `./gradlew publishToMavenLocal`
//          in a local clone (see README).
val scannerCoordinates: String =
    if (project.hasProperty("fixed")) {
        project.findProperty("fixedCoordinates")?.toString()
            ?: "io.github.sergio-sastre.ComposablePreviewScanner:android:0.9.1"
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
