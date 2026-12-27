pluginManagement {
    repositories {
        google()
        gradlePluginPortal()
        mavenCentral()
    }

    plugins {
        kotlin("multiplatform").version(extra["kotlin.version"] as String)
        id("org.jetbrains.compose").version(extra["compose.version"] as String)
        kotlin("plugin.compose").version(extra["kotlin.version"] as String)
        id("com.mikepenz.aboutlibraries.plugin").version(extra["aboutlibraries.version"] as String)
        id("de.infix.testBalloon").version(extra["testballoon.version"] as String)
    }
}

rootProject.name = "Clip4Moni"
