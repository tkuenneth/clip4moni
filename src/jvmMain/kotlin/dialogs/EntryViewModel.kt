/*
 * EntryViewModel.kt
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
