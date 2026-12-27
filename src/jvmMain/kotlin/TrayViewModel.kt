/*
 * TrayViewModel.kt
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

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class TrayUiState(
    val snippets: List<Snippet>,
    val launchItems: List<LaunchItem>,
    val isDialogOpen: Boolean = false,
)

class TrayViewModel(private val store: SnippetStore, launchItems: List<LaunchItem>) {

    private val _uiState = MutableStateFlow(TrayUiState(snippets = store.load(), launchItems = launchItems))
    val uiState: StateFlow<TrayUiState> = _uiState.asStateFlow()

    fun reload(): Boolean {
        val snippets = store.load()
        val changed = snippets != _uiState.value.snippets
        _uiState.update { it.copy(snippets = snippets) }
        return changed
    }

    fun add(snippet: Snippet) = save(_uiState.value.snippets + snippet)

    fun save(snippets: List<Snippet>) {
        store.save(snippets)
        _uiState.update { it.copy(snippets = snippets) }
    }

    fun withDialog(action: () -> Unit) {
        if (_uiState.value.isDialogOpen) return
        setDialogOpen(true)
        try {
            action()
        } finally {
            setDialogOpen(false)
        }
    }

    private fun setDialogOpen(isDialogOpen: Boolean) {
        _uiState.update { it.copy(isDialogOpen = isDialogOpen) }
    }
}
