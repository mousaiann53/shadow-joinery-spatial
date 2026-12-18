pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
        // PICO Spatial SDK artifacts are hosted on ByteDance's Volcengine
        // Maven repository (the repository the PICO Spatial template wires).
        maven { url = uri("https://artifact.bytedance.com/repository/Volcengine") }
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://artifact.bytedance.com/repository/Volcengine") }
    }
}
rootProject.name = "shadow-joinery-spatial"
include(":app")
