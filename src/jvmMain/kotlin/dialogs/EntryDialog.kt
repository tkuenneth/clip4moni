/*
 * EntryDialog.kt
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

import androidx.compose.foundation.ContextMenuDataProvider
import androidx.compose.foundation.ContextMenuItem
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.thomaskuenneth.clip4moni.PluginManager
import com.thomaskuenneth.clip4moni.generated.resources.Res
import com.thomaskuenneth.clip4moni.generated.resources.cancel
import com.thomaskuenneth.clip4moni.generated.resources.contents
import com.thomaskuenneth.clip4moni.generated.resources.description
import com.thomaskuenneth.clip4moni.generated.resources.save
import com.thomaskuenneth.clip4moni.generated.resources.save_failed
import org.jetbrains.compose.resources.stringResource

@Composable
fun EntryDialog(viewModel: EntryViewModel, onClose: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SideEffect(viewModel) { viewModel.initialize() }
    SideEffect(uiState.isSaved) { if (uiState.isSaved) onClose() }
    EntryContent(
        uiState = uiState,
        canSave = viewModel.canSave,
        description = viewModel.description,
        contents = viewModel.contents,
        onPlugin = viewModel::applyPlugin,
        onSave = viewModel::save,
        onCancel = onClose,
    )
}

@Composable
private fun EntryContent(
    uiState: EntryUiState,
    canSave: Boolean,
    description: TextFieldState,
    contents: TextFieldState,
    onPlugin: (String) -> Unit = {},
    onSave: () -> Unit = {},
    onCancel: () -> Unit = {},
) {
    DialogLayout(
        buttons = {
            DismissButton(Res.string.cancel, onClick = onCancel)
            ConfirmButton(Res.string.save, onClick = onSave, enabled = canSave)
        },
    ) {
        TextField(
            state = description,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(Res.string.description)) },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            onKeyboardAction = { if (canSave) onSave() },
            lineLimits = TextFieldLineLimits.SingleLine,
            shape = TextFieldDefaults.roundedShape,
            colors = TextFieldDefaults.tonalColors(),
        )
        ContentsField(contents = contents, enabled = !uiState.isLoading, onPlugin = onPlugin)
        if (uiState.saveFailed) {
            Text(text = stringResource(Res.string.save_failed), color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun ColumnScope.ContentsField(contents: TextFieldState, enabled: Boolean, onPlugin: (String) -> Unit) {
    val scrollState = rememberScrollState()
    ContextMenuDataProvider(
        items = { PluginManager.getPlugins().map { name -> ContextMenuItem(name) { onPlugin(name) } } },
    ) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            TextField(
                state = contents,
                modifier = Modifier.fillMaxSize(),
                enabled = enabled,
                label = { Text(stringResource(Res.string.contents)) },
                scrollState = scrollState,
                shape = TextFieldDefaults.roundedShape,
                colors = TextFieldDefaults.tonalColors(),
            )
            VerticalScrollbar(
                adapter = rememberScrollbarAdapter(scrollState),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .padding(top = 16.dp, end = 4.dp, bottom = 8.dp),
            )
        }
    }
}

private const val PREVIEW_CONTENTS =
    "Vielen Dank für Ihre Nachricht.\n\nIch bin zurzeit nicht im Büro und lese meine Mails erst nach meiner Rückkehr."

@Preview(widthDp = 560, heightDp = 480)
@Composable
internal fun EntryPreview() = Clip4MoniTheme(isDark = false) {
    EntryContent(
        uiState = EntryUiState(isLoading = false),
        canSave = true,
        description = TextFieldState("Abwesenheitsnotiz"),
        contents = TextFieldState(PREVIEW_CONTENTS),
    )
}

@Preview(widthDp = 560, heightDp = 480)
@Composable
internal fun EntrySaveFailedPreview() = Clip4MoniTheme(isDark = true) {
    EntryContent(
        uiState = EntryUiState(isLoading = false, saveFailed = true),
        canSave = true,
        description = TextFieldState("Abwesenheitsnotiz"),
        contents = TextFieldState(PREVIEW_CONTENTS),
    )
}
