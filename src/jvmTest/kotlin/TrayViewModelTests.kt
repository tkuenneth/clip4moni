/*
 * TrayViewModelTests.kt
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

import com.thomaskuenneth.clip4moni.data.ForegroundApp
import com.thomaskuenneth.clip4moni.data.Settings
import com.thomaskuenneth.clip4moni.dialogs.FakeClipboardRepository
import com.thomaskuenneth.clip4moni.dialogs.FakeSettingsRepository
import com.thomaskuenneth.clip4moni.dialogs.FakeSnippetRepository
import de.infix.testBalloon.framework.core.TestCompartment
import de.infix.testBalloon.framework.core.TestConfig
import de.infix.testBalloon.framework.core.testScope
import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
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
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

private const val FRONT = "to front"
private const val BACK = "back to Editor"
private val first = Snippet("First", "1")
private val second = Snippet("Second", "2")

@OptIn(ExperimentalCoroutinesApi::class)
val TrayViewModelTests by testSuite(
    compartment = { TestCompartment.MainDispatcher(testConfig = TestConfig.testScope(isEnabled = false)) },
) {
    test("the snippets are there from the start and follow the repository") {
        trayTest {
            assertEquals(listOf(first), viewModel.uiState.value.snippets)

            snippets.snippets.value = listOf(first, second)
            scope.advanceUntilIdle()

            assertEquals(listOf(first, second), viewModel.uiState.value.snippets)
        }
    }

    test("choosing a snippet puts its contents on the clipboard and returns to the app before") {
        trayTest {
            viewModel.copySnippet(first)
            scope.advanceUntilIdle()

            assertEquals("contents", clipboard.text)
            assertEquals(listOf(FRONT, BACK), foreground)
            assertFalse(isBusy())
        }
    }

    test("a plugin changes the clipboard without a dialog") {
        trayTest {
            clipboard.text = "text"

            viewModel.runPlugin(Messages.getString("MI_UPPERCASE"))
            scope.runCurrent()
            assertTrue(isBusy())
            scope.advanceUntilIdle()

            assertEquals("TEXT", clipboard.text)
            assertNull(viewModel.uiState.value.dialog)
            assertEquals(listOf(FRONT, BACK), foreground)
        }
    }

    test("every menu entry with a dialog opens its own, in front, and closing returns to the app before") {
        val dialogs = mapOf<AppDialog, TrayViewModel.() -> Unit>(
            AppDialog.SnippetList to TrayViewModel::editList,
            AppDialog.NewEntry("text") to TrayViewModel::addFromClipboard,
            AppDialog.ShowContents("text") to { runPlugin(PluginManager.MI_SHOW_CONTENTS) },
            AppDialog.Replace("text") to { runPlugin(PluginManager.MI_REPLACE) },
            AppDialog.Settings to TrayViewModel::showSettings,
            AppDialog.About to TrayViewModel::showInfo,
        )
        for ((dialog, open) in dialogs) {
            trayTest {
                clipboard.text = "text"

                viewModel.open()
                scope.advanceUntilIdle()
                assertEquals(dialog, viewModel.uiState.value.dialog)
                assertTrue(isBusy())
                assertEquals(listOf(FRONT), foreground)

                viewModel.closeDialog()
                viewModel.closeDialog()
                scope.advanceUntilIdle()
                assertNull(viewModel.uiState.value.dialog)
                assertFalse(isBusy())
                assertEquals(listOf(FRONT, BACK), foreground)
                assertEquals("text", clipboard.text)
            }
        }
    }

    test("a second dialog does not open while one is open") {
        trayTest {
            viewModel.showInfo()
            viewModel.showSettings()
            scope.advanceUntilIdle()
            viewModel.editList()
            scope.advanceUntilIdle()

            assertEquals(AppDialog.About, viewModel.uiState.value.dialog)
            assertEquals(listOf(FRONT), foreground)
        }
    }

    test("the replaced text goes to the clipboard and the dialog closes") {
        trayTest {
            viewModel.runPlugin(PluginManager.MI_REPLACE)
            scope.advanceUntilIdle()

            viewModel.onReplaced("other")
            scope.advanceUntilIdle()

            assertEquals("other", clipboard.text)
            assertNull(viewModel.uiState.value.dialog)
        }
    }

    test("the menu works again after an entry that failed") {
        var busyAfterFailure = true

        assertFailsWith<NoSuchElementException> {
            trayTest {
                viewModel.copySnippet(Snippet("Missing", "3"))
                scope.advanceUntilIdle()
                busyAfterFailure = isBusy()
            }
        }

        assertFalse(busyAfterFailure)
    }

    test("a program is started without a dialog") {
        trayTest {
            viewModel.launch(listOf("open", "-a", "Safari"))

            assertEquals(listOf(listOf("open", "-a", "Safari")), started)
            assertFalse(isBusy())
        }
    }

    test("the snippets folder is watched once, and again after it changes") {
        trayTest {
            viewModel.initialize()
            viewModel.initialize()
            scope.advanceUntilIdle()
            assertEquals(1, snippets.watches)

            settings.save(settings.settings.value.copy(bringToFront = false))
            scope.advanceUntilIdle()
            assertEquals(1, snippets.watches)

            settings.save(settings.settings.value.copy(snippetsDirectory = "/other"))
            scope.advanceUntilIdle()
            assertEquals(2, snippets.watches)
        }
    }
}

private class TrayTest(val scope: TestScope) {
    val snippets = FakeSnippetRepository(first to "contents", second to "other")
        .apply { snippets.value = listOf(first) }
    val settings = FakeSettingsRepository(Settings("/snippets", bringToFront = true))
    val clipboard = FakeClipboardRepository()
    val foreground = mutableListOf<String>()
    val started = mutableListOf<List<String>>()
    val viewModel = TrayViewModel(
        snippetRepository = snippets,
        settingsRepository = settings,
        clipboardRepository = clipboard,
        foregroundApp = object : ForegroundApp {
            override suspend fun bringToFront(): String {
                foreground += FRONT
                return "Editor"
            }

            override suspend fun returnTo(previousApp: String?) {
                foreground += "back to $previousApp"
            }
        },
        launchItems = emptyList(),
        startProgram = started::add,
    )

    fun isBusy() = viewModel.uiState.value.isBusy
}

@OptIn(ExperimentalCoroutinesApi::class)
private fun trayTest(block: suspend TrayTest.() -> Unit) {
    Dispatchers.setMain(StandardTestDispatcher())
    try {
        runTest {
            val test = TrayTest(this)
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { test.viewModel.uiState.collect {} }
            test.block()
        }
    } finally {
        Dispatchers.resetMain()
    }
}
