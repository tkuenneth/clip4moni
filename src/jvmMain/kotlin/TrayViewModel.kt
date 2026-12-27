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

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.thomaskuenneth.clip4moni.data.ClipboardRepository
import com.thomaskuenneth.clip4moni.data.ForegroundApp
import com.thomaskuenneth.clip4moni.data.SettingsRepository
import com.thomaskuenneth.clip4moni.data.SnippetRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AppDialog {
    data object SnippetList : AppDialog
    data class NewEntry(val clipboardText: String) : AppDialog
    data class ShowContents(val clipboardText: String) : AppDialog
    data class Replace(val clipboardText: String) : AppDialog
    data object Settings : AppDialog
    data object About : AppDialog
}

data class TrayUiState(
    val snippets: List<Snippet>,
    val launchItems: List<LaunchItem>,
    val isBusy: Boolean = false,
    val dialog: AppDialog? = null,
)

class TrayViewModel(
    private val snippetRepository: SnippetRepository,
    private val settingsRepository: SettingsRepository,
    private val clipboardRepository: ClipboardRepository,
    private val foregroundApp: ForegroundApp,
    private val launchItems: List<LaunchItem>,
    private val startProgram: (List<String>) -> Unit,
) : ViewModel(), TrayActions {

    private data class Interaction(val isBusy: Boolean = false, val dialog: AppDialog? = null)

    private val interaction = MutableStateFlow(Interaction())
    private var previousApp: String? = null
    private var initializeCalled = false

    val uiState: StateFlow<TrayUiState> =
        combine(snippetRepository.snippets, interaction, ::uiStateOf).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = uiStateOf(snippetRepository.snippets.value, interaction.value),
        )

    fun initialize() {
        if (initializeCalled) return
        initializeCalled = true
        viewModelScope.launch {
            settingsRepository.settings
                .map { it.snippetsDirectory }
                .distinctUntilChanged()
                .collectLatest { snippetRepository.watch() }
        }
    }

    override fun copySnippet(snippet: Snippet) = interact {
        clipboardRepository.write(snippetRepository.readContents(snippet))
        null
    }

    override fun runPlugin(name: String) = interact {
        val text = readClipboard()
        when (name) {
            PluginManager.MI_SHOW_CONTENTS -> AppDialog.ShowContents(text)
            PluginManager.MI_REPLACE -> AppDialog.Replace(text)
            else -> {
                PluginManager.callPlugin(name, text)?.let(clipboardRepository::write)
                null
            }
        }
    }

    override fun launch(arguments: List<String>) = startProgram(arguments)

    override fun addFromClipboard() = interact { AppDialog.NewEntry(readClipboard()) }

    override fun editList() = interact { AppDialog.SnippetList }

    override fun showInfo() = interact { AppDialog.About }

    override fun showSettings() = interact { AppDialog.Settings }

    fun onReplaced(text: String) {
        clipboardRepository.write(text)
        closeDialog()
    }

    fun closeDialog() {
        if (interaction.value.dialog == null) return
        interaction.value = Interaction(isBusy = true)
        viewModelScope.launch { finish() }
    }

    private fun interact(action: suspend () -> AppDialog?) {
        if (interaction.value.isBusy) return
        interaction.value = Interaction(isBusy = true)
        viewModelScope.launch {
            previousApp = foregroundApp.bringToFront()
            var dialog: AppDialog? = null
            try {
                dialog = action()
            } finally {
                if (dialog == null) finish() else interaction.value = Interaction(isBusy = true, dialog = dialog)
            }
        }
    }

    private suspend fun finish() {
        foregroundApp.returnTo(previousApp)
        interaction.value = Interaction()
    }

    private suspend fun readClipboard(): String {
        delay(CLIPBOARD_DELAY_MILLIS)
        return clipboardRepository.read()
    }

    private fun uiStateOf(snippets: List<Snippet>, interaction: Interaction) =
        TrayUiState(snippets, launchItems, interaction.isBusy, interaction.dialog)

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val CLIPBOARD_DELAY_MILLIS = 250L
    }
}
