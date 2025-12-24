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
        maven {
            url = uri("https://github.com/psiegman/mvn-repo/raw/master/releases")
        }
        maven {
            url = uri("https://raw.githubusercontent.com/psiegman/mvn-repo/master/releases/")
        }
    }
}

rootProject.name = "MyLib"
include(":app")
 