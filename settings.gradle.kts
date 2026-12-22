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
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    // Nicht FAIL: Das Kotlin-Plugin meldet seine Web-Werkzeuge zusätzlich selbst an. Verwendet
    // werden trotzdem nur die Quellen hier.
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        google()
        mavenCentral()

        // Werkzeuge für den Web-Build
        fun tool(url: String, group: String, module: String, pattern: String) = exclusiveContent {
            forRepository {
                ivy(url) {
                    patternLayout { artifact(pattern) }
                    metadataSources { artifact() }
                }
            }
            filter { includeModule(group, module) }
        }
        tool("https://nodejs.org/dist", "org.nodejs", "node", "v[revision]/[artifact](-v[revision]-[classifier]).[ext]")
        tool("https://github.com/yarnpkg/yarn/releases/download", "com.yarnpkg", "yarn", "v[revision]/[artifact](-v[revision]).[ext]")
        tool("https://github.com/WebAssembly/binaryen/releases/download", "com.github.webassembly", "binaryen", "version_[revision]/[module]-version_[revision]-[classifier].[ext]")
    }
}

rootProject.name = "pokerhelp"
include(":app")
include(":desktop")
include(":shared")
include(":web")
