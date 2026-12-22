import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    implementation(project(":shared"))
    implementation(compose.desktop.currentOs)
    // Stellt Dispatchers.Main auf dem Desktop bereit.
    implementation(libs.kotlinx.coroutines.swing)
    testImplementation(libs.junit)
    testImplementation(libs.jb.compose.ui.test.junit4)
}

compose.desktop {
    application {
        mainClass = "de.wolxxx.pokerhelp.MainKt"
        // Das Java von Android Studio enthält kein jpackage, deshalb ein vollständiges JDK.
        javaHome = javaToolchains.launcherFor {
            languageVersion = JavaLanguageVersion.of(21)
            vendor = JvmVendorSpec.AMAZON
        }.get().metadata.installationPath.asFile.absolutePath

        nativeDistributions {
            // Jedes Format lässt sich nur auf seinem eigenen System bauen.
            targetFormats(TargetFormat.Deb, TargetFormat.Msi, TargetFormat.Dmg)
            packageName = "PokerHelp"
            packageVersion = providers.gradleProperty("appVersion").getOrElse("1.0.0")
            description = "Hilft beim Auswerten von Texas-Hold'em-Runden"
            vendor = "wolxXx"

            linux {
                packageName = "pokerhelp"
                iconFile.set(project.file("icons/icon.png"))
                menuGroup = "Game"
                shortcut = true
            }
            windows {
                iconFile.set(project.file("icons/icon.ico"))
                menu = true
                shortcut = true
                // Feste ID, damit neue Versionen die alte ersetzen.
                upgradeUuid = "761bc33d-7150-4925-964e-0ad8601021f3"
            }
            macOS {
                iconFile.set(project.file("icons/icon.icns"))
                bundleID = "de.wolxxx.pokerhelp"
            }
        }
    }
}
