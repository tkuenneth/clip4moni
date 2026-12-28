/*
 * AppDialogs.kt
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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindow
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.rememberDialogState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.thomaskuenneth.clip4moni.AppDialog
import com.thomaskuenneth.clip4moni.Snippet
import com.thomaskuenneth.clip4moni.data.MailApp
import com.thomaskuenneth.clip4moni.generated.resources.Res
import com.thomaskuenneth.clip4moni.generated.resources.about
import com.thomaskuenneth.clip4moni.generated.resources.edit_entries
import com.thomaskuenneth.clip4moni.generated.resources.edit_entry
import com.thomaskuenneth.clip4moni.generated.resources.new_entry
import com.thomaskuenneth.clip4moni.generated.resources.open_source_licenses
import com.thomaskuenneth.clip4moni.generated.resources.replace
import com.thomaskuenneth.clip4moni.generated.resources.settings
import com.thomaskuenneth.clip4moni.generated.resources.show_contents
import com.thomaskuenneth.clip4moni.generated.resources.tray_icon
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

internal val DialogWidth = 560.dp
private val LargeHeight = 520.dp
internal val SmallHeight = 360.dp

@Composable
fun AppDialogs(dialog: AppDialog?, onReplaced: (String) -> Unit, onClose: () -> Unit) {
    when (dialog) {
        null -> Unit
        AppDialog.SnippetList -> SnippetListWindow(onClose)
        is AppDialog.NewEntry -> EntryWindow(Res.string.new_entry, null, dialog.clipboardText, onClose)
        is AppDialog.ShowContents -> ShowContentsWindow(dialog.clipboardText, onClose)
        is AppDialog.Replace -> ReplaceWindow(dialog.clipboardText, onReplaced, onClose)
        AppDialog.Settings -> AppDialogWindow(Res.string.settings, SmallHeight, onClose) {
            SettingsDialog(viewModel = koinViewModel(), onClose = onClose)
        }
        AppDialog.About -> AboutWindow(onClose)
    }
}

@Composable
private fun SnippetListWindow(onClose: () -> Unit) = AppDialogWindow(Res.string.edit_entries, LargeHeight, onClose) {
    val viewModel = koinViewModel<SnippetListViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SnippetListDialog(viewModel = viewModel, onClose = onClose)
    uiState.editedSnippet?.let { snippet ->
        EntryWindow(Res.string.edit_entry, snippet, clipboardText = "", onClose = viewModel::onEditClosed)
    }
}

@Composable
private fun EntryWindow(title: StringResource, snippet: Snippet?, clipboardText: String, onClose: () -> Unit) =
    AppDialogWindow(title, LargeHeight, onClose) {
        val viewModel = koinViewModel<EntryViewModel> { parametersOf(snippet, clipboardText) }
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        EntryDialog(viewModel = viewModel, onClose = onClose)
        when (uiState.contentsDialog) {
            null -> Unit
            ContentsDialog.Show ->
                ShowContentsWindow(viewModel.contents.text.toString(), viewModel::onContentsDialogClosed)
            ContentsDialog.Replace -> ReplaceWindow(
                viewModel.contents.text.toString(), viewModel::onReplaced, viewModel::onContentsDialogClosed,
            )
        }
    }

@Composable
private fun ShowContentsWindow(contents: String, onClose: () -> Unit) =
    AppDialogWindow(Res.string.show_contents, LargeHeight, onClose) {
        ShowContentsDialog(viewModel = koinViewModel { parametersOf(contents) }, onClose = onClose)
    }

@Composable
private fun ReplaceWindow(contents: String, onReplaced: (String) -> Unit, onClose: () -> Unit) =
    AppDialogWindow(Res.string.replace, SmallHeight, onClose) {
        ReplaceDialog(viewModel = koinViewModel { parametersOf(contents) }, onReplaced = onReplaced, onClose = onClose)
    }

@Composable
private fun AboutWindow(onClose: () -> Unit) = AppDialogWindow(Res.string.about, LargeHeight, onClose) {
    val viewModel = koinViewModel<AboutViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AboutDialog(uiState = uiState, onShowLicenses = { viewModel.showLicenses(true) }, onClose = onClose)
    if (uiState.showLicenses) {
        val closeLicenses = { viewModel.showLicenses(false) }
        AppDialogWindow(Res.string.open_source_licenses, LargeHeight, closeLicenses) {
            LicensesDialog(onClose = closeLicenses)
        }
    }
}

@Composable
private fun AppDialogWindow(title: StringResource, height: Dp, onClose: () -> Unit, content: @Composable () -> Unit) {
    DialogWindow(
        onCloseRequest = onClose,
        state = rememberDialogState(
            position = WindowPosition(Alignment.Center),
            width = DialogWidth,
            height = height,
        ),
        title = stringResource(title),
        icon = painterResource(Res.drawable.tray_icon),
        resizable = false,
        onKeyEvent = { event ->
            (event.type == KeyEventType.KeyDown && event.key == Key.Escape).also { if (it) onClose() }
        },
    ) {
        val browser = LocalUriHandler.current
        val mailApp = koinInject<MailApp>()
        CompositionLocalProvider(LocalUriHandler provides remember(browser, mailApp) { MailUriHandler(browser, mailApp) }) {
            Clip4MoniTheme(content = content)
        }
    }
}
