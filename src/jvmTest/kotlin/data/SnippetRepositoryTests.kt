/*
 * SnippetRepositoryTests.kt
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
package com.thomaskuenneth.clip4moni.data

import com.thomaskuenneth.clip4moni.FileHelper
import com.thomaskuenneth.clip4moni.FileSnippetStore
import com.thomaskuenneth.clip4moni.Helper
import com.thomaskuenneth.clip4moni.Snippet
import de.infix.testBalloon.framework.core.testSuite
import java.io.File
import java.nio.file.Files
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull

private val first = Snippet("First", "1")
private val second = Snippet("Second", "2")
private val third = Snippet("Third", "3")
private val WATCH_TIMEOUT = 40.seconds
private val WATCH_INTERVAL = 11.seconds

@OptIn(ExperimentalCoroutinesApi::class)
val SnippetRepositoryTests by testSuite {
    test("a new snippet goes to the end of the list and its contents are stored") {
        snippetTest(first) { directory, repository ->
            assertTrue(repository.save(second, "Gr\u00fc\u00dfe"))

            assertEquals(listOf(first, second), repository.snippets.value)
            assertEquals(listOf(first, second), directory.storedList())
            assertEquals("Gr\u00fc\u00dfe", repository.readContents(second))
        }
    }

    test("a changed snippet keeps its place") {
        snippetTest(first, second) { directory, repository ->
            val renamed = first.copy(title = "Renamed")

            assertTrue(repository.save(renamed, "changed"))

            assertEquals(listOf(renamed, second), repository.snippets.value)
            assertEquals(listOf(renamed, second), directory.storedList())
            assertEquals("changed", repository.readContents(renamed))
        }
    }

    test("a snippet that cannot be written does not appear in the list") {
        snippetTest(first) { directory, repository ->
            assertTrue(File(directory, second.fileName).mkdir())

            assertFalse(repository.save(second, "text"))

            assertEquals(listOf(first), repository.snippets.value)
            assertEquals(listOf(first), directory.storedList())
        }
    }

    test("deleting removes the snippet and its file, and nothing else") {
        snippetTest(first, second) { directory, repository ->
            repository.delete(first)

            assertEquals(listOf(second), repository.snippets.value)
            assertEquals(listOf(second), directory.storedList())
            assertFalse(File(directory, first.fileName).exists())
            assertTrue(File(directory, second.fileName).exists())
        }
    }

    test("a snippet that is not in the list is neither deleted nor moved") {
        snippetTest(first, second) { directory, repository ->
            assertTrue(File(directory, "other").createNewFile())

            repository.delete(Snippet("Other", "other"))
            repository.move(Snippet("Other", "other"), toIndex = 1)

            assertEquals(listOf(first, second), repository.snippets.value)
            assertTrue(File(directory, "other").exists())
        }
    }

    test("a snippet moves to any place in the list, and nowhere else") {
        snippetTest(first, second, third) { directory, repository ->
            repository.move(first, toIndex = 2)
            assertEquals(listOf(second, third, first), repository.snippets.value)
            assertEquals(listOf(second, third, first), directory.storedList())

            repository.move(first, toIndex = 0)
            assertEquals(listOf(first, second, third), repository.snippets.value)

            repository.move(first, toIndex = -1)
            repository.move(first, toIndex = 3)
            assertEquals(listOf(first, second, third), repository.snippets.value)
        }
    }

    test("a snippet dropped where it was does not write the list") {
        snippetTest(first, second) { directory, repository ->
            assertTrue(File(directory, Helper.LISTNAME).delete())

            repository.move(second, toIndex = 1)

            assertFalse(File(directory, Helper.LISTNAME).exists())
        }
    }

    test("a list changed by another program is taken over") {
        snippetTest(first) { directory, repository ->
            directory.store().save(listOf(second))

            repository.reload()

            assertEquals(listOf(second), repository.snippets.value)
        }
    }

    test("repairing lists every snippet file and nothing else") {
        snippetTest(first, second) { directory, repository ->
            File(directory, "notes.txt").writeText("not a snippet")
            File(directory, Helper.LISTNAME).let { FileHelper.saveFile(it, "") }

            repository.repair()

            val repaired = listOf(Snippet("#1", first.fileName), Snippet("#2", second.fileName))
            assertEquals(repaired, repository.snippets.value)
            assertEquals(repaired, directory.storedList())
        }
    }

    test("watching takes over a list that another program changes, and ends when it is cancelled") {
        val directory = Files.createTempDirectory("clip4moni").toFile()
        try {
            runBlocking {
                val repository = FileSnippetRepository({ directory }, Dispatchers.IO)
                val watching = launch(Dispatchers.Default) { repository.watch() }

                withTimeout(WATCH_TIMEOUT) {
                    while (repository.snippets.value.isEmpty()) {
                        directory.store().save(listOf(second))
                        withTimeoutOrNull(WATCH_INTERVAL) { repository.snippets.first { it.isNotEmpty() } }
                    }
                    assertEquals(listOf(second), repository.snippets.value)
                    watching.cancelAndJoin()
                }
            }
        } finally {
            directory.deleteRecursively()
        }
    }

    test("a folder that does not exist or has an invalid name is not watched") {
        runTest {
            for (name in listOf("/does/not/exist", "invalid\u0000name")) {
                FileSnippetRepository({ File(name) }, StandardTestDispatcher(testScheduler)).watch()
            }
        }
    }

    test("snippets saved at the same time are all kept") {
        val directory = Files.createTempDirectory("clip4moni").toFile()
        val snippets = List(100) { Snippet("Title $it", "$it") }
        try {
            runBlocking {
                val repository = FileSnippetRepository({ directory }, Dispatchers.IO)

                snippets.map { snippet -> launch(Dispatchers.Default) { repository.save(snippet, "text") } }.joinAll()

                assertEquals(snippets.toSet(), repository.snippets.value.toSet())
                assertEquals(snippets.toSet(), directory.store().load().toSet())
            }
        } finally {
            directory.deleteRecursively()
        }
    }

    test("saving waits for the dispatcher for files") {
        snippetTest(first) { directory, repository ->
            launch(UnconfinedTestDispatcher(testScheduler)) { repository.save(second, "text") }
            assertFalse(File(directory, second.fileName).exists())

            advanceUntilIdle()

            assertTrue(File(directory, second.fileName).exists())
        }
    }
}

private fun snippetTest(vararg snippets: Snippet, block: suspend TestScope.(File, SnippetRepository) -> Unit) = runTest {
    val directory = Files.createTempDirectory("clip4moni").toFile()
    try {
        snippets.forEach { FileHelper.saveFile(File(directory, it.fileName), it.title) }
        directory.store().save(snippets.toList())
        block(directory, FileSnippetRepository({ directory }, StandardTestDispatcher(testScheduler)))
    } finally {
        directory.deleteRecursively()
    }
}

private fun File.store() = FileSnippetStore { File(this, Helper.LISTNAME) }
private fun File.storedList() = store().load()
