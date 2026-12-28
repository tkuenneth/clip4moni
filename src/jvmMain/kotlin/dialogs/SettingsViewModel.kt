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
