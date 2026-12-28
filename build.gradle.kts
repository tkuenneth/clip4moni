import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import java.util.*
import java.io.*

plugins {
    kotlin("multiplatform")
    id("org.jetbrains.compose")
    kotlin("plugin.compose")
    id("com.mikepenz.aboutlibraries.plugin")
    id("de.infix.testBalloon")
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
    ?: error("VERSION not found in ${file.absolutePath}")
val buildVersion = properties.getProperty("BUILD_VERSION")
    ?: error("BUILD_VERSION not found in ${file.absolutePath}")

repositories {
    google()
    mavenCentral()
}

kotlin {
    jvmToolchain(21)
    jvm()
    sourceSets {
        commonMain.dependencies {
            implementation("org.jetbrains.compose.components:components-resources:${property("compose.version")}")
        }
        jvmMain.dependencies {
            implementation("org.jetbrains.compose.ui:ui:${property("compose.version")}")
            implementation("org.jetbrains.compose.ui:ui-tooling-preview:${property("compose.version")}")
            implementation("org.jetbrains.compose.foundation:foundation:${property("compose.version")}")
            implementation("org.jetbrains.compose.material3:material3:${property("compose.version")}")
            implementation("org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-compose:${property("lifecycle.version")}")
            implementation("org.jetbrains.androidx.lifecycle:lifecycle-runtime-compose:${property("lifecycle.version")}")
            implementation("io.insert-koin:koin-compose-viewmodel:${property("koin.version")}")
            implementation("io.github.vinceglb:filekit-dialogs:${property("filekit.version")}")
            implementation("com.mikepenz:aboutlibraries-compose-m3:${property("aboutlibraries.version")}")
            implementation("sh.calvin.reorderable:reorderable:${property("reorderable.version")}")
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:${property("coroutines.version")}")
        }
        jvmTest.dependencies {
            implementation("de.infix.testBalloon:testBalloon-framework-core:${property("testballoon.version")}")
            implementation("org.jetbrains.compose.ui:ui-test:${property("compose.version")}")
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:${property("coroutines.version")}")
            implementation(kotlin("test"))
        }
    }
}

compose.resources {
    packageOfResClass = "com.thomaskuenneth.clip4moni.generated.resources"
}

abstract class GenerateAboutLibrariesConfig : DefaultTask() {

    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val thirdParty: DirectoryProperty

    @get:OutputDirectory
    abstract val config: DirectoryProperty

    @TaskAction
    fun generate() {
        val libraries = config.get().dir("libraries").asFile
        val licenses = config.get().dir("licenses").asFile
        config.get().asFile.deleteRecursively()
        libraries.mkdirs()
        licenses.mkdirs()
        thirdParty.get().asFile.listFiles(File::isDirectory).orEmpty().forEach { component ->
            File(component, LIBRARY).copyTo(File(libraries, "${component.name}.json"))
            val text = component.listFiles { file -> file.isFile && !file.isHidden && file.name !in setOf(LIBRARY, LICENSE) }.orEmpty().single()
            val details = JsonSlurper().parse(File(component, LICENSE)) as Map<*, *>
            File(licenses, "${component.name}.json").writeText(JsonOutput.toJson(details + ("content" to text.readText())))
        }
    }

    private companion object {
        const val LIBRARY = "library.json"
        const val LICENSE = "license.json"
    }
}

val generateAboutLibrariesConfig = tasks.register<GenerateAboutLibrariesConfig>("generateAboutLibrariesConfig") {
    thirdParty = layout.projectDirectory.dir("third_party")
    config = layout.buildDirectory.dir("generated/aboutLibrariesConfig")
}

aboutLibraries {
    collect {
        configPath = generateAboutLibrariesConfig.flatMap { it.config }
        fetchRemoteLicense = true
        gitHubApiToken = providers.gradleProperty("github.pat")
    }
    export {
        prettyPrint = true
        outputFile = file("src/jvmMain/composeResources/files/aboutlibraries.json")
    }
}

tasks.withType<Test>().configureEach {
    inputs.dir("artwork").withPathSensitivity(PathSensitivity.RELATIVE)
    inputs.file(".idea/icon.svg").withPathSensitivity(PathSensitivity.RELATIVE)
}

val macExtraPlistKeys: String
    get() = """
        <key>LSUIElement</key>
        <string>1</string>
    """.trim()

compose.desktop {
    application {
        mainClass = "com.thomaskuenneth.clip4moni.MainKt"
        javaHome = javaToolchains.launcherFor(java.toolchain).get().metadata.installationPath.asFile.absolutePath
        buildTypes.release.proguard {
            optimize.set(false)
            configurationFiles.from(project.file("proguard-rules.pro"))
        }
        nativeDistributions {
            modules("java.instrument", "java.prefs", "jdk.accessibility", "jdk.unsupported")
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "Clip4Moni"
            packageVersion = version.toString()
            description = "Manage text snippets"
            copyright = "Copyright 2008 - 2026 Thomas Kuenneth"
            vendor = "Thomas Kuenneth"
            macOS {
                bundleID = "com.thomaskuenneth.clip4moni"
                packageBuildVersion = buildVersion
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
            linux {
                modules("jdk.security.auth")
            }
        }
    }
}
