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
    }
}

rootProject.name = "LockGuard"

include(":app")
include(":core:compat")
include(":core:designsystem")
include(":feature:auth")
include(":feature:biometric")
include(":feature:permissions")
include(":feature:discovery")
include(":feature:monitoring")
include(":feature:locking")