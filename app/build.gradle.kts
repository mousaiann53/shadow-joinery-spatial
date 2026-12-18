plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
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
    // Volcengine Maven repository declared in settings.gradle.kts. The
    // spatial scene binds SpatialLayout windows (passthrough courtyard +
    // codex) and ray/hand lamp dragging to these artifacts; the pure-Kotlin
    // core stays dependency-free and JVM-testable.
    implementation(platform("com.pico.spatial:bom:6.2.8"))
    implementation("com.pico.spatial.core:core")
    implementation("com.pico.spatial.ui:platform")
    implementation("com.pico.spatial.ui:foundation")
    implementation("com.pico.spatial.ui:design")
    implementation("com.pico.spatial.sense:sense")
    implementation("com.pico.spatial.tracking:tracking")

    testImplementation("junit:junit:4.13.2")
}
