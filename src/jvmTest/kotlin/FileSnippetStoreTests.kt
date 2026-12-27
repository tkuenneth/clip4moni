/*
 * FileSnippetStoreTests.kt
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
import java.nio.file.Files
import kotlin.test.assertEquals

val FileSnippetStoreTests by testSuite {
    test("snippets come back as they were saved") {
        withListFile { file ->
            val snippets = listOf(Snippet("Gr\u00fc\u00dfe | Signatur", "1"), Snippet("Address", "2"))

            FileSnippetStore { file }.save(snippets)

            assertEquals(snippets, FileSnippetStore { file }.load())
        }
    }

    test("a list written by an earlier version is read") {
        withListFile { file ->
            file.writeText("\u0002\u0009\u0000\u00085|Hello|1700000000000\n3|a|b|1700000000001")

            assertEquals(
                listOf(Snippet("Hello", "1700000000000"), Snippet("a|b", "1700000000001")),
                FileSnippetStore { file }.load(),
            )
        }
    }

    test("empty and damaged lines are left out") {
        withListFile { file ->
            file.writeText("\nno length\nx|Hello|1\n5|Hello|1\n9|Hello|1\n-1|Hello|1\n5|Hello\n5\n\n")

            assertEquals(listOf(Snippet("Hello", "1")), FileSnippetStore { file }.load())
        }
    }

    test("a second line for the same file is left out") {
        withListFile { file ->
            file.writeText("5|Hello|1\n5|Again|1\n7|Address|2")

            assertEquals(listOf(Snippet("Hello", "1"), Snippet("Address", "2")), FileSnippetStore { file }.load())
        }
    }

    test("a list with Windows line ends is read") {
        withListFile { file ->
            file.writeText("5|Hello|1\r\n7|Address|2\r\n")

            assertEquals(listOf(Snippet("Hello", "1"), Snippet("Address", "2")), FileSnippetStore { file }.load())
        }
    }

    test("a missing list is empty") {
        withListFile { file -> assertEquals(emptyList(), FileSnippetStore { file }.load()) }
    }
}

private fun withListFile(block: (File) -> Unit) {
    val directory = Files.createTempDirectory("clip4moni").toFile()
    try {
        block(File(directory, Helper.LISTNAME))
    } finally {
        directory.deleteRecursively()
    }
}
