import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
}

kotlin {
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        outputModuleName = "pokerhelp"
        browser {
            commonWebpackConfig {
                outputFileName = "pokerhelp.js"
            }
        }
        binaries.executable()
    }

    sourceSets {
        wasmJsMain.dependencies {
            implementation(project(":shared"))
            implementation(libs.jb.compose.components.resources)
            implementation(libs.kotlinx.browser)
        }
    }
}

compose.resources {
    generateResClass = always
    packageOfResClass = "de.wolxxx.pokerhelp.resources"
}
