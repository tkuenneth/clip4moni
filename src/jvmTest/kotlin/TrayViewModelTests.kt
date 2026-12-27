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

import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private val first = Snippet("First", "1")
private val second = Snippet("Second", "2")

val TrayViewModelTests by testSuite {
    test("the stored snippets are there from the start") {
        assertEquals(listOf(first), viewModel(FakeSnippetStore(listOf(first))).uiState.value.snippets)
    }

    test("a new snippet goes to the end and is stored") {
        val store = FakeSnippetStore(listOf(first))
        val viewModel = viewModel(store)

        viewModel.add(second)

        assertEquals(listOf(first, second), viewModel.uiState.value.snippets)
        assertEquals(listOf(first, second), store.stored)
    }

    test("a changed title is published and stored") {
        val store = FakeSnippetStore(listOf(first, second))
        val viewModel = viewModel(store)
        val renamed = first.copy(title = "Renamed")

        viewModel.save(listOf(renamed, second))

        assertEquals(listOf(renamed, second), viewModel.uiState.value.snippets)
        assertEquals(listOf(renamed, second), store.stored)
    }

    test("a list changed by another program is taken over and reported") {
        val store = FakeSnippetStore(listOf(first))
        val viewModel = viewModel(store)
        store.stored = listOf(second)

        assertTrue(viewModel.reload())

        assertEquals(listOf(second), viewModel.uiState.value.snippets)
    }

    test("reading back our own changes reports nothing new") {
        val viewModel = viewModel(FakeSnippetStore(listOf(first)))
        viewModel.add(second)

        assertFalse(viewModel.reload())
    }

    test("an open dialog is published until it is closed") {
        val viewModel = viewModel(FakeSnippetStore(emptyList()))
        assertFalse(viewModel.uiState.value.isDialogOpen)

        viewModel.withDialog { assertTrue(viewModel.uiState.value.isDialogOpen) }

        assertFalse(viewModel.uiState.value.isDialogOpen)
    }

    test("a second dialog does not open while one is open") {
        val viewModel = viewModel(FakeSnippetStore(emptyList()))
        val opened = mutableListOf<String>()

        viewModel.withDialog {
            opened += "first"
            viewModel.withDialog { opened += "second" }
            assertTrue(viewModel.uiState.value.isDialogOpen)
        }

        assertEquals(listOf("first"), opened)
    }

    test("a dialog that fails does not block the next one") {
        val viewModel = viewModel(FakeSnippetStore(emptyList()))

        assertFailsWith<IllegalStateException> { viewModel.withDialog { error("dialog failed") } }

        assertFalse(viewModel.uiState.value.isDialogOpen)
    }
}

private fun viewModel(store: SnippetStore) = TrayViewModel(store, launchItems = emptyList())

private class FakeSnippetStore(var stored: List<Snippet>) : SnippetStore {
    override fun load() = stored
    override fun save(snippets: List<Snippet>) {
        stored = snippets
    }
}
