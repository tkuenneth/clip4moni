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

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.thomaskuenneth.clip4moni.PluginManager
import com.thomaskuenneth.clip4moni.Snippet
import com.thomaskuenneth.clip4moni.data.SnippetRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ContentsDialog { Show, Replace }

data class EntryUiState(
    val isLoading: Boolean,
    val saveFailed: Boolean = false,
    val isSaved: Boolean = false,
    val contentsDialog: ContentsDialog? = null,
)

class EntryViewModel(
    private val snippetRepository: SnippetRepository,
    private val snippet: Snippet?,
    clipboardText: String = "",
    now: () -> Long = System::currentTimeMillis,
) : ViewModel() {

    val description = TextFieldState(snippet?.title.orEmpty())
    val contents = TextFieldState(if (snippet == null) clipboardText else "")

    val canSave by computedStateOf { description.text.isNotEmpty() && contents.text.isNotEmpty() }

    private val fileName = snippet?.fileName ?: now().toString()

    private val _uiState = MutableStateFlow(EntryUiState(isLoading = snippet != null))
    val uiState: StateFlow<EntryUiState> = _uiState.asStateFlow()

    private var initializeCalled = false

    fun initialize() {
        if (initializeCalled) return
        initializeCalled = true
        if (snippet == null) return
        viewModelScope.launch {
            contents.setTextAndPlaceCursorAtEnd(snippetRepository.readContents(snippet))
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun applyPlugin(name: String) {
        when (name) {
            PluginManager.MI_SHOW_CONTENTS -> showContentsDialog(ContentsDialog.Show)
            PluginManager.MI_REPLACE -> showContentsDialog(ContentsDialog.Replace)
            else -> PluginManager.callPlugin(name, contents.text.toString())?.let(contents::setTextAndPlaceCursorAtEnd)
        }
    }

    fun onReplaced(text: String) {
        contents.setTextAndPlaceCursorAtEnd(text)
        showContentsDialog(null)
    }

    fun onContentsDialogClosed() = showContentsDialog(null)

    fun save() {
        val title = description.text.lines().joinToString(" ")
        viewModelScope.launch {
            val saved = snippetRepository.save(Snippet(title, fileName), contents.text.toString())
            _uiState.update { it.copy(isSaved = saved, saveFailed = !saved) }
        }
    }

    private fun showContentsDialog(dialog: ContentsDialog?) {
        _uiState.update { it.copy(contentsDialog = dialog) }
    }
}
