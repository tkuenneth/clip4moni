/*
 * Copyright 2026 Thomas Kuenneth
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.thomaskuenneth.clip4moni.data

import de.infix.testBalloon.framework.core.testSuite
import java.io.File
import java.nio.file.Files
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest

private const val DEFAULT_DIRECTORY = "/default"

@OptIn(ExperimentalCoroutinesApi::class)
val SettingsRepositoryTests by testSuite {
    test("without stored values the defaults apply") {
        assertEquals(Settings(DEFAULT_DIRECTORY, bringToFront = true), repository(InMemoryPreferences()).settings.value)
    }

    test("settings stored by an earlier version are read") {
        val preferences = InMemoryPreferences().apply {
            put("SnippetsDir", "/snippets")
            putBoolean("MacOSXWorkaround", false)
        }

        assertEquals(Settings("/snippets", bringToFront = false), repository(preferences).settings.value)
    }

    test("saved settings are published and stored") {
        val preferences = InMemoryPreferences()
        val repository = repository(preferences)
        val settings = Settings("/other", bringToFront = false)

        repository.save(settings)

        assertEquals(settings, repository.settings.value)
        assertEquals(settings, repository(preferences).settings.value)
    }

    test("only an existing folder that can be read is a readable directory") {
        val directory = Files.createTempDirectory("clip4moni").toFile()
        try {
            val file = File(directory, "file").apply { writeText("text") }
            val locked = File(directory, "locked").apply { mkdir() }
            check(locked.setReadable(false) && !locked.canRead())
            val paths = listOf(directory.path, "", " ", File(directory, "missing").path, file.path, locked.path)

            runTest {
                val repository = repository(InMemoryPreferences(), StandardTestDispatcher(testScheduler))
                assertEquals(listOf(directory.path), paths.filter { repository.isReadableDirectory(it) })
            }
        } finally {
            directory.deleteRecursively()
        }
    }

    test("the folder is checked on the dispatcher for files") {
        runTest {
            val repository = repository(InMemoryPreferences(), StandardTestDispatcher(testScheduler))
            val check = async(UnconfinedTestDispatcher(testScheduler)) { repository.isReadableDirectory("/") }
            assertFalse(check.isCompleted)

            assertTrue(check.await())
        }
    }
}

private fun repository(preferences: InMemoryPreferences, ioDispatcher: CoroutineDispatcher = StandardTestDispatcher()) =
    PreferencesSettingsRepository(preferences, DEFAULT_DIRECTORY, ioDispatcher)
