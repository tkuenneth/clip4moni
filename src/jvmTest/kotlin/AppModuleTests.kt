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
