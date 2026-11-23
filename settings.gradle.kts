pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // JitPack es obligatorio para MPAndroidChart: no esta en Maven Central.
        maven { url = uri("https://jitpack.io") }
    }
}
rootProject.name = "WalletView"
include(":app")
