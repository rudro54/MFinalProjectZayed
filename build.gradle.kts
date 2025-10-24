// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    id("com.google.dagger.hilt.android") version "2.57.2" apply false
}

// Force consistent Hilt versions across all configurations to avoid annotation-processor mismatch
subprojects {
    configurations.all {
        resolutionStrategy.force(
            "com.google.dagger:hilt-android:2.57.2",
            "com.google.dagger:hilt-compiler:2.57.2",
            // Ensure kotlinx-metadata-jvm is new enough to support Kotlin 2.x metadata (v2.1.0)
            "org.jetbrains.kotlinx:kotlinx-metadata-jvm:0.6.0"
        )
    }
}
