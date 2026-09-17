pluginManagement {
    repositories {
        maven("https://nexus.gtnewhorizons.com/repository/public/")
        gradlePluginPortal()
        mavenCentral()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.4.0"
}

rootProject.name = "ThalliumFixes"
