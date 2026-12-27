import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import java.util.*
import java.io.*

plugins {
    kotlin("multiplatform")
    id("org.jetbrains.compose")
    kotlin("plugin.compose")
}

group = "com.thomaskuenneth.clip4moni"
val properties = Properties()
val file = rootProject.file("src/jvmMain/resources/version.properties")
if (file.isFile) {
    InputStreamReader(FileInputStream(file), Charsets.UTF_8).use { reader ->
        properties.load(reader)
    }
} else error("${file.absolutePath} not found")
version = properties.getProperty("VERSION")

repositories {
    google()
    mavenCentral()
}

kotlin {
    jvmToolchain(21)
    jvm()
    sourceSets {
        jvmMain.dependencies {
            implementation("org.jetbrains.compose.ui:ui:${property("compose.version")}")
        }
    }
}

val macExtraPlistKeys: String
    get() = """
        <key>LSUIElement</key>
        <string>1</string>
    """.trim()

compose.desktop {
    application {
        mainClass = "com.thomaskuenneth.clip4moni.MainKt"
        nativeDistributions {
            modules("java.instrument", "java.prefs", "java.scripting", "jdk.unsupported")
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "Clip4Moni"
            packageVersion = version.toString()
            description = "Manage text snippets"
            copyright = "2008 - 2023 Thomas Kuenneth. All rights reserved."
            vendor = "Thomas Kuenneth"
            macOS {
                bundleID = "com.thomaskuenneth.clip4moni"
                signing {
                    sign.set(
                        providers.environmentVariable("CI")
                            .map { it == "true" }
                            .orElse(false)
                    )
                    identity.set("Developer ID Application: Thomas Kuenneth (5DM49G5542)")
                }
                infoPlist {
                    extraKeysRawXml = macExtraPlistKeys
                }
                iconFile.set(project.file("artwork/Clip4Moni.icns"))
            }
            windows {
                iconFile.set(project.file("artwork/Clip4Moni.ico"))
                menuGroup = "Thomas Kuenneth"
            }
        }
    }
}
