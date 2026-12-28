/*
 * ArtworkTests.kt
 *
 * This file is part of Clip4Moni.
 *
 * Copyright (C) 2026  Thomas Kuenneth
 *
 * Clip4Moni is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License version 2
 * as published by the Free Software Foundation.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA.
 */
package com.thomaskuenneth.clip4moni

import de.infix.testBalloon.framework.core.testSuite
import java.io.File
import java.nio.file.Path
import kotlin.io.path.createTempDirectory
import kotlin.io.path.readBytes
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

val ArtworkTests by testSuite {
    testFixture { createTempDirectory("clip4moni") } closeWith { toFile().deleteRecursively() } asParameterForEach {
        test("the icon script draws the committed SVG files byte for byte") { directory ->
            runScript(ICON_SCRIPT, directory, "--drawing-only")

            assertWritesCommittedFiles(directory, "artwork/app_icon.svg", ".idea/icon.svg", TRAY_ICON)
        }

        if (File(INKSCAPE).exists()) {
            test("the icon script makes the committed icons from the drawing byte for byte") { directory ->
                runScript(ICON_SCRIPT, directory)

                assertWritesCommittedFiles(
                    directory,
                    "artwork/Clip4Moni.icns",
                    "artwork/Clip4Moni.ico",
                    "src/jvmMain/resources/com/thomaskuenneth/clip4moni/graphics/logo.png",
                )
            }
        }

        if (listOf("rsvg-convert", "magick").all { File(HOMEBREW, it).exists() }) {
            test("the preview script draws the committed GitHub preview byte for byte") { directory ->
                runScript("artwork/render_github_preview.py", directory)

                assertWritesCommittedFiles(directory, "artwork/GitHub social media preview.png")
            }

            test("the disk image script draws the committed background byte for byte") { directory ->
                runScript("artwork/render_dmg_background.py", directory)

                assertWritesCommittedFiles(directory, "artwork/dmg-background.png")
            }
        }
    }
}

private const val ICON_SCRIPT = "artwork/render_app_icon.py"
private const val TRAY_ICON = "src/jvmMain/composeResources/drawable/tray_icon.svg"
private const val INKSCAPE = "/Applications/Inkscape.app"
private const val HOMEBREW = "/opt/homebrew/bin"
private const val TOOL_DIRECTORIES = "$HOMEBREW:/usr/local/bin:/usr/bin:/bin"

private fun runScript(script: String, directory: Path, vararg options: String) {
    val python = ProcessBuilder("python3", "-I", script, directory.toString(), *options)
        .redirectErrorStream(true)
        .apply { environment()["PATH"] = TOOL_DIRECTORIES }
        .start()
    val output = python.inputStream.bufferedReader().readText()
    assertEquals(0, python.waitFor(), output)
}

private fun assertWritesCommittedFiles(directory: Path, vararg names: String) {
    for (name in names) {
        assertContentEquals(File(name).readBytes(), directory.resolve(name).readBytes(), name)
    }
}
