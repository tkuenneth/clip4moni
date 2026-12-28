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

    fun move(snippet: Snippet, toIndex: Int) {
        viewModelScope.launch { snippetRepository.move(snippet, toIndex) }
    }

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
