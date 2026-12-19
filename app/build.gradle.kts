plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.mousai.shadowjoinery"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.mousai.shadowjoinery"
        minSdk = 29
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
    buildFeatures {
        // The spatial windows are Compose content declared through the
        // PICO Spatial SDK DSL (DefaultWindowContainer / WindowContainer).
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

dependencies {
    // PICO Spatial SDK 6.2.8 (PICO OS 6), resolved through its BOM from the
    // Volcengine Maven repository declared in settings.gradle.kts. The app
    // code uses these artifacts directly: Application.launch +
    // DefaultWindowContainer/WindowContainer (ui:foundation),
    // SpatialLaunchActivity + openWindowContainer (ui:platform), and
    // PicoTheme/Text/Button/Slider (ui:design). The pure-Kotlin core stays
    // dependency-free and JVM-testable.
    implementation(platform("com.pico.spatial:bom:6.2.8"))
    implementation("com.pico.spatial.core:core")
    implementation("com.pico.spatial.ui:platform")
    implementation("com.pico.spatial.ui:foundation")
    implementation("com.pico.spatial.ui:design")
    implementation("com.pico.spatial.sense:sense")
    implementation("com.pico.spatial.tracking:tracking")

    // Compose layout (Column/Row/Spacer/padding) for the spatial windows.
    // The SDK AARs already bring Compose runtime 1.10.4 at compile scope
    // and their own forked ui/foundation artifacts (their POMs exclude
    // androidx.compose.ui:ui and androidx.compose.foundation:foundation),
    // so no Compose BOM and no androidx ui/foundation dependencies are
    // added here — they would duplicate the SDK's classes. Only
    // foundation-layout is missing at compile scope (the SDK brings it
    // at runtime scope), so it is declared explicitly at the SDK's
    // pinned Compose version, excluding the androidx ui artifacts the
    // SDK replaces.
    implementation("androidx.compose.foundation:foundation-layout:1.10.4") {
        exclude(group = "androidx.compose.ui", module = "ui")
        exclude(group = "androidx.compose.ui", module = "ui-android")
    }

    testImplementation("junit:junit:4.13.2")
}
