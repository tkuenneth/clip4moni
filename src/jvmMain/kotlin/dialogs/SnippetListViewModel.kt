/*
 * SnippetListViewModel.kt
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

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.thomaskuenneth.clip4moni.Snippet
import com.thomaskuenneth.clip4moni.data.ClipboardRepository
import com.thomaskuenneth.clip4moni.data.SnippetRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SnippetListUiState(
    val snippets: List<Snippet>,
    val selectedIndex: Int,
    val editedSnippet: Snippet? = null,
) {
    val selected: Snippet? get() = snippets.getOrNull(selectedIndex)
    val canMoveUp: Boolean get() = selectedIndex > 0
    val canMoveDown: Boolean get() = selected != null && selectedIndex < snippets.lastIndex
}

class SnippetListViewModel(
    private val snippetRepository: SnippetRepository,
    private val clipboardRepository: ClipboardRepository,
) : ViewModel() {

    private val selectedFileName = MutableStateFlow(snippetRepository.snippets.value.firstOrNull()?.fileName)

    private val editedSnippet = MutableStateFlow<Snippet?>(null)

    val uiState: StateFlow<SnippetListUiState> =
        combine(snippetRepository.snippets, selectedFileName, editedSnippet, ::uiStateOf).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = uiStateOf(
                snippetRepository.snippets.value, selectedFileName.value, editedSnippet.value,
            ),
        )

    fun select(snippet: Snippet) {
        selectedFileName.value = snippet.fileName
    }

    fun moveUp(snippet: Snippet) = move(snippet, offset = -1)

    fun moveDown(snippet: Snippet) = move(snippet, offset = 1)

    fun edit(snippet: Snippet) {
        editedSnippet.value = snippet
    }

    fun onEditClosed() {
        editedSnippet.value = null
    }

    fun delete(snippet: Snippet) {
        viewModelScope.launch { snippetRepository.delete(snippet) }
    }

    fun copy(snippet: Snippet) {
        viewModelScope.launch { clipboardRepository.write(snippetRepository.readContents(snippet)) }
    }

    private fun move(snippet: Snippet, offset: Int) {
        viewModelScope.launch { snippetRepository.move(snippet, offset) }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

private fun uiStateOf(snippets: List<Snippet>, selectedFileName: String?, editedSnippet: Snippet?) =
    SnippetListUiState(
        snippets = snippets,
        selectedIndex = snippets.indexOfFirst { it.fileName == selectedFileName },
        editedSnippet = editedSnippet,
    )
