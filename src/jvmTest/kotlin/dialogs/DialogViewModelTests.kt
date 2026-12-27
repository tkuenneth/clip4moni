/*
 * DialogViewModelTests.kt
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
package com.thomaskuenneth.clip4moni.dialogs

import com.thomaskuenneth.clip4moni.Messages
import com.thomaskuenneth.clip4moni.PluginManager
import com.thomaskuenneth.clip4moni.Snippet
import com.thomaskuenneth.clip4moni.data.Settings
import de.infix.testBalloon.framework.core.TestCompartment
import de.infix.testBalloon.framework.core.TestConfig
import de.infix.testBalloon.framework.core.testScope
import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

private val first = Snippet("First", "1")
private val second = Snippet("Second", "2")
private val storedSettings = Settings("/snippets", bringToFront = true)

@OptIn(ExperimentalCoroutinesApi::class)
val DialogViewModelTests by testSuite(
    compartment = { TestCompartment.MainDispatcher(testConfig = TestConfig.testScope(isEnabled = false)) },
) {
    test("the first snippet is selected when the list opens") {
        viewModelTest {
            val viewModel = snippetList(FakeSnippetRepository(first to "a", second to "b"))

            assertEquals(first, viewModel.uiState.value.selected)
            assertFalse(viewModel.uiState.value.canMoveUp)
            assertTrue(viewModel.uiState.value.canMoveDown)
        }
    }

    test("a moved snippet stays selected") {
        viewModelTest {
            val viewModel = snippetList(FakeSnippetRepository(first to "a", second to "b"))

            viewModel.moveDown(first)
            advanceUntilIdle()

            assertEquals(SnippetListUiState(listOf(second, first), selectedIndex = 1), viewModel.uiState.value)
            assertTrue(viewModel.uiState.value.canMoveUp)
            assertFalse(viewModel.uiState.value.canMoveDown)

            viewModel.moveUp(first)
            advanceUntilIdle()
            assertEquals(listOf(first, second), viewModel.uiState.value.snippets)
        }
    }

    test("a renamed snippet stays selected") {
        viewModelTest {
            val repository = FakeSnippetRepository(first to "a", second to "b")
            val viewModel = snippetList(repository)
            val renamed = first.copy(title = "Renamed")

            repository.snippets.value = listOf(renamed, second)
            advanceUntilIdle()

            assertEquals(renamed, viewModel.uiState.value.selected)
        }
    }

    test("after deleting nothing is selected, so a second click deletes nothing") {
        viewModelTest {
            val viewModel = snippetList(FakeSnippetRepository(first to "a", second to "b"))

            viewModel.delete(first)
            advanceUntilIdle()

            assertEquals(listOf(second), viewModel.uiState.value.snippets)
            assertNull(viewModel.uiState.value.selected)
            assertFalse(viewModel.uiState.value.canMoveUp)
            assertFalse(viewModel.uiState.value.canMoveDown)
        }
    }

    test("the snippet being edited is published until its dialog closes") {
        viewModelTest {
            val viewModel = snippetList(FakeSnippetRepository(first to "a", second to "b"))

            viewModel.edit(second)
            advanceUntilIdle()
            assertEquals(second, viewModel.uiState.value.editedSnippet)

            viewModel.onEditClosed()
            advanceUntilIdle()
            assertNull(viewModel.uiState.value.editedSnippet)
        }
    }

    test("copying puts the contents of the snippet on the clipboard") {
        viewModelTest {
            val clipboard = FakeClipboardRepository()
            val viewModel = snippetList(FakeSnippetRepository(first to "a", second to "b"), clipboard)

            viewModel.copy(second)
            advanceUntilIdle()

            assertEquals("b", clipboard.text)
        }
    }

    test("a new entry starts with the clipboard and is saved under the time") {
        viewModelTest {
            val repository = FakeSnippetRepository()
            val viewModel = EntryViewModel(repository, snippet = null, clipboardText = "copied", now = { 42 })
            viewModel.initialize()
            assertTrue(viewModel.uiState.value.isNew)
            assertFalse(viewModel.uiState.value.isLoading)

            viewModel.description.edit { append("Title") }
            viewModel.save()
            advanceUntilIdle()

            assertTrue(viewModel.uiState.value.isSaved)
            assertEquals(listOf(Snippet("Title", "42")), repository.snippets.value)
            assertEquals("copied", repository.contents["42"])
        }
    }

    test("an existing entry is loaded and saved under its own name") {
        viewModelTest {
            val repository = FakeSnippetRepository(first to "a")
            val viewModel = EntryViewModel(repository, first)
            assertTrue(viewModel.uiState.value.isLoading)

            viewModel.initialize()
            advanceUntilIdle()
            assertEquals("a", viewModel.contents.text.toString())
            assertFalse(viewModel.uiState.value.isLoading)

            viewModel.contents.edit { append("b") }
            viewModel.initialize()
            viewModel.save()
            advanceUntilIdle()

            assertEquals(listOf(first), repository.snippets.value)
            assertEquals("ab", repository.contents[first.fileName])
        }
    }

    test("an entry that cannot be saved stays open and says so") {
        viewModelTest {
            val repository = FakeSnippetRepository().apply { canSave = false }
            val viewModel = EntryViewModel(repository, snippet = null, clipboardText = "copied")

            viewModel.save()
            advanceUntilIdle()
            assertTrue(viewModel.uiState.value.saveFailed)
            assertFalse(viewModel.uiState.value.isSaved)

            repository.canSave = true
            viewModel.save()
            advanceUntilIdle()
            assertFalse(viewModel.uiState.value.saveFailed)
            assertTrue(viewModel.uiState.value.isSaved)
        }
    }

    test("line breaks in a description become blanks, because the list has one line per entry") {
        viewModelTest {
            val repository = FakeSnippetRepository()
            val viewModel = EntryViewModel(repository, snippet = null, now = { 1 })

            viewModel.description.edit { append("two\nlines") }
            viewModel.save()
            advanceUntilIdle()

            assertEquals("two lines", repository.snippets.value.single().title)
        }
    }

    test("a plugin changes the contents of the entry") {
        viewModelTest {
            val viewModel = EntryViewModel(FakeSnippetRepository(), snippet = null, clipboardText = "text")

            viewModel.applyPlugin(Messages.getString("MI_UPPERCASE"))

            assertEquals("TEXT", viewModel.contents.text.toString())
        }
    }

    test("plugins with a dialog of their own open it and leave the contents alone") {
        viewModelTest {
            val viewModel = EntryViewModel(FakeSnippetRepository(), snippet = null, clipboardText = "text")

            viewModel.applyPlugin(PluginManager.MI_SHOW_CONTENTS)
            assertEquals(ContentsDialog.Show, viewModel.uiState.value.contentsDialog)
            viewModel.onContentsDialogClosed()
            assertNull(viewModel.uiState.value.contentsDialog)

            viewModel.applyPlugin(PluginManager.MI_REPLACE)
            assertEquals(ContentsDialog.Replace, viewModel.uiState.value.contentsDialog)
            assertEquals("text", viewModel.contents.text.toString())
            viewModel.onReplaced("other")
            assertNull(viewModel.uiState.value.contentsDialog)
            assertEquals("other", viewModel.contents.text.toString())
        }
    }

    test("changed settings are stored and the snippets of the new folder are read") {
        viewModelTest {
            val settings = FakeSettingsRepository(storedSettings)
            val snippets = FakeSnippetRepository()
            val chooser = FakeDirectoryChooser("/other")
            val viewModel = SettingsViewModel(settings, snippets, chooser, isMac = true)
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

            viewModel.chooseDirectory("title")
            advanceUntilIdle()
            viewModel.setBringToFront(false)
            assertEquals(storedSettings, settings.settings.value)
            viewModel.save()
            advanceUntilIdle()

            assertEquals(storedSettings.snippetsDirectory, chooser.initialPath)
            assertEquals(Settings("/other", bringToFront = false), settings.settings.value)
            assertEquals(1, snippets.reloads)
            assertTrue(viewModel.uiState.value.isSaved)
        }
    }

    test("choosing no folder keeps the current one") {
        viewModelTest {
            val viewModel = settings(FakeDirectoryChooser(chosen = null))

            viewModel.chooseDirectory("title")
            advanceUntilIdle()

            assertEquals(storedSettings.snippetsDirectory, viewModel.snippetsDirectory.text.toString())
        }
    }

    test("repairing works at once, without saving the settings") {
        viewModelTest {
            val snippets = FakeSnippetRepository()
            val viewModel = settings(FakeDirectoryChooser(chosen = null), snippets)

            viewModel.repair()
            advanceUntilIdle()

            assertEquals(1, snippets.repairs)
            assertFalse(viewModel.uiState.value.isSaved)
        }
    }

    test("escape sequences are decoded and shown again as they are") {
        val viewModel = ShowContentsViewModel("N\\u00fcrnberg")

        viewModel.setDecoded(true)
        assertEquals(ShowContentsUiState("N\u00fcrnberg", isDecoded = true), viewModel.uiState.value)

        viewModel.setDecoded(false)
        assertEquals(ShowContentsUiState("N\\u00fcrnberg", isDecoded = false), viewModel.uiState.value)
    }

    test("replacing uses regular expressions and their groups") {
        assertEquals("b-a", replace("a-b", expression = "(\\w)-(\\w)", replacement = "$2-$1").replace())
    }

    test("an invalid expression or replacement is reported until it is corrected") {
        val viewModel = replace("a", expression = "(", replacement = "$9")
        assertNull(viewModel.replace())
        assertEquals(ReplaceError.Expression, viewModel.error.value)

        viewModel.expression.edit { replace(0, length, "a") }
        assertNull(viewModel.replace())
        assertEquals(ReplaceError.Replacement, viewModel.error.value)

        viewModel.replacement.edit { replace(0, length, "$") }
        assertNull(viewModel.replace())
        assertEquals(ReplaceError.Replacement, viewModel.error.value)

        viewModel.replacement.edit { replace(0, length, "b") }
        assertEquals("b", viewModel.replace())
        assertNull(viewModel.error.value)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
private fun viewModelTest(block: suspend TestScope.() -> Unit) {
    Dispatchers.setMain(StandardTestDispatcher())
    try {
        runTest(testBody = block)
    } finally {
        Dispatchers.resetMain()
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
private fun TestScope.snippetList(
    repository: FakeSnippetRepository,
    clipboard: FakeClipboardRepository = FakeClipboardRepository(),
) = SnippetListViewModel(repository, clipboard).also { viewModel ->
    backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
}

private fun settings(chooser: FakeDirectoryChooser, snippets: FakeSnippetRepository = FakeSnippetRepository()) =
    SettingsViewModel(FakeSettingsRepository(storedSettings), snippets, chooser, isMac = true)

private fun replace(contents: String, expression: String, replacement: String) =
    ReplaceViewModel(contents).apply {
        this.expression.edit { append(expression) }
        this.replacement.edit { append(replacement) }
    }
