// Top-level build file. Versions are pinned here so the app module and the
// future PICO Spatial SDK module share one toolchain.
plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    // Compose compiler ships as a Kotlin plugin since Kotlin 2.0; its
    // version must match the Kotlin version. The PICO Spatial SDK UI is
    // Compose-based, so the app module applies it.
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
}
