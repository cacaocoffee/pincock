pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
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

rootProject.name = "pincock"

include(":app")

// core/* — leaf libraries
include(":core:designsystem")
include(":core:ui")
include(":core:model")
include(":core:data")
include(":core:common")

// feature/* — one folder per screen group
include(":feature:splash")
include(":feature:auth")
include(":feature:home")
include(":feature:session")
include(":feature:archive")
include(":feature:memory")
include(":feature:viral")
