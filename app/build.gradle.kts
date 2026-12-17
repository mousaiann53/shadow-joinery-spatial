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
    // The game core is pure Kotlin with no Android dependencies; only the
    // unit tests need JUnit. PICO Spatial SDK artifacts join here when the
    // in-headset scene lands.
    testImplementation("junit:junit:4.13.2")
}
