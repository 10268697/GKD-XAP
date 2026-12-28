pluginManagement {
    repositories {
        mavenCentral()
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        maven("https://jitpack.io")
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "gkd-x"
include(
    ":benchmark",
    ":gkd-aidl",
    ":gkd-app",
    ":gkd-db",
    ":gkd-hidden-api",
    ":gkd-priv-ui",
    ":gkd-selector",
)

dependencyResolutionManagement {
    repositories {
        // Locally built Miuix 0.9.5-rc07 (not yet on Maven Central); scoped to this group only.
        maven {
            url = uri("libs/miuix-rc07")
            content { includeGroup("top.yukonga.miuix.kmp") }
        }
        mavenCentral()
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        maven("https://jitpack.io")
    }
}
