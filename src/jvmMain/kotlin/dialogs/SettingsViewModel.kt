/*
 * SettingsViewModel.kt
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
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.thomaskuenneth.clip4moni.data.DirectoryChooser
import com.thomaskuenneth.clip4moni.data.Settings
import com.thomaskuenneth.clip4moni.data.SettingsRepository
import com.thomaskuenneth.clip4moni.data.SnippetRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val bringToFront: Boolean,
    val isBringToFrontAvailable: Boolean,
    val canSave: Boolean = false,
    val isSaved: Boolean = false,
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val snippetRepository: SnippetRepository,
    private val directoryChooser: DirectoryChooser,
    isMac: Boolean,
) : ViewModel() {

    val snippetsDirectory = TextFieldState(settingsRepository.settings.value.snippetsDirectory)

    private val _uiState = MutableStateFlow(
        SettingsUiState(
            bringToFront = settingsRepository.settings.value.bringToFront,
            isBringToFrontAvailable = isMac,
        )
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<SettingsUiState> = combine(
        _uiState,
        snapshotFlow { snippetsDirectory.text.toString() }.mapLatest(settingsRepository::isReadableDirectory),
    ) { uiState, isReadable -> uiState.copy(canSave = isReadable) }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = _uiState.value,
    )

    fun chooseDirectory(title: String) {
        viewModelScope.launch {
            directoryChooser.chooseDirectory(title, snippetsDirectory.text.toString())
                ?.let(snippetsDirectory::setTextAndPlaceCursorAtEnd)
        }
    }

    fun setBringToFront(bringToFront: Boolean) {
        _uiState.update { it.copy(bringToFront = bringToFront) }
    }

    fun repair() {
        viewModelScope.launch { snippetRepository.repair() }
    }

    fun save() {
        settingsRepository.save(
            Settings(
                snippetsDirectory = snippetsDirectory.text.toString(),
                bringToFront = _uiState.value.bringToFront,
            )
        )
        viewModelScope.launch {
            snippetRepository.reload()
            _uiState.update { it.copy(isSaved = true) }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
