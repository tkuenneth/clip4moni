/*
 * AppModuleTests.kt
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

import com.thomaskuenneth.clip4moni.data.ClipboardRepository
import com.thomaskuenneth.clip4moni.data.InMemoryPreferences
import com.thomaskuenneth.clip4moni.data.SettingsRepository
import com.thomaskuenneth.clip4moni.data.SnippetRepository
import com.thomaskuenneth.clip4moni.dialogs.FakeClipboardRepository
import com.thomaskuenneth.clip4moni.dialogs.SnippetListViewModel
import de.infix.testBalloon.framework.core.TestCompartment
import de.infix.testBalloon.framework.core.testSuite
import java.io.File
import java.nio.file.Files
import java.util.prefs.Preferences
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import org.koin.core.Koin
import org.koin.dsl.koinApplication
import org.koin.dsl.module

val AppModuleTests by testSuite(compartment = { TestCompartment.RealTime }) {
    test("the settings stay where the released versions stored them") {
        assertEquals("com.thomaskuenneth.clip4moni.Clip4Moni", PREFERENCES_NODE)
    }

    test("a snippets folder that does not exist yet is created") {
        withApp { _ ->
            val repository = get<SnippetRepository>()

            repository.save(Snippet("Title", "1"), "text")

            assertEquals("text", repository.readContents(Snippet("Title", "1")))
        }
    }

    test("a snippet moved in the list moves in the tray menu and in the stored list") {
        withApp { directory ->
            val snippets = List(3) { Snippet("Title $it", "$it") }
            snippets.forEach { get<SnippetRepository>().save(it, "text") }
            val moved = listOf(snippets[1], snippets[2], snippets[0])

            get<SnippetListViewModel>().move(snippets[0], toIndex = 2)

            withTimeout(5.seconds) { get<TrayViewModel>().uiState.first { it.snippets == moved } }
            assertEquals(moved, FileSnippetStore { File(directory, Helper.LISTNAME) }.load())
        }
    }
}

private suspend fun withApp(block: suspend Koin.(File) -> Unit) {
    val parent = Files.createTempDirectory("clip4moni").toFile()
    val directory = File(parent, "new/folder")
    val testModule = module {
        single<Preferences> { InMemoryPreferences() }
        single<ClipboardRepository> { FakeClipboardRepository() }
    }
    val application = koinApplication { modules(appModule, testModule) }
    try {
        val settings = application.koin.get<SettingsRepository>()
        settings.save(settings.settings.value.copy(snippetsDirectory = directory.path))
        application.koin.block(directory)
    } finally {
        application.close()
        parent.deleteRecursively()
    }
}
