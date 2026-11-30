pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
    resolutionStrategy {
        eachPlugin {
            if (requested.id.namespace == "com.android.tools.build") {
                useVersion("8.5.0")
            }
            if (requested.id.namespace == "org.jetbrains.kotlin.android") {
                useVersion("2.0.20")
            }
            if (requested.id.id == "org.jetbrains.kotlin.plugin.compose") {
                useVersion("2.0.20")
            }
        }
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Auralyx"
include(":app")