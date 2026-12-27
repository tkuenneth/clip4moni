/*
 * SettingsDialog.kt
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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.thomaskuenneth.clip4moni.generated.resources.Res
import com.thomaskuenneth.clip4moni.generated.resources.bring_to_front
import com.thomaskuenneth.clip4moni.generated.resources.cancel
import com.thomaskuenneth.clip4moni.generated.resources.choose
import com.thomaskuenneth.clip4moni.generated.resources.repair
import com.thomaskuenneth.clip4moni.generated.resources.save
import com.thomaskuenneth.clip4moni.generated.resources.snippets_directory
import org.jetbrains.compose.resources.stringResource

@Composable
fun SettingsDialog(viewModel: SettingsViewModel, onClose: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SideEffect(uiState.isSaved) { if (uiState.isSaved) onClose() }
    SettingsContent(
        uiState = uiState,
        snippetsDirectory = viewModel.snippetsDirectory,
        onChooseDirectory = viewModel::chooseDirectory,
        onRepair = viewModel::repair,
        onBringToFrontChange = viewModel::setBringToFront,
        onSave = viewModel::save,
        onCancel = onClose,
    )
}

@Composable
private fun SettingsContent(
    uiState: SettingsUiState,
    snippetsDirectory: TextFieldState,
    onChooseDirectory: (String) -> Unit = {},
    onRepair: () -> Unit = {},
    onBringToFrontChange: (Boolean) -> Unit = {},
    onSave: () -> Unit = {},
    onCancel: () -> Unit = {},
) {
    val directoryLabel = stringResource(Res.string.snippets_directory)
    DialogLayout(
        buttons = {
            DismissButton(Res.string.cancel, onClick = onCancel)
            ConfirmButton(Res.string.save, onClick = onSave, enabled = uiState.canSave)
        },
    ) {
        TextField(
            state = snippetsDirectory,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(directoryLabel) },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            onKeyboardAction = { if (uiState.canSave) onSave() },
            lineLimits = TextFieldLineLimits.SingleLine,
            shape = TextFieldDefaults.roundedShape,
            colors = TextFieldDefaults.tonalColors(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { onChooseDirectory(directoryLabel) }, shapes = ButtonDefaults.shapes()) {
                Text(stringResource(Res.string.choose))
            }
            TextButton(onClick = onRepair, shapes = ButtonDefaults.shapes()) {
                Text(stringResource(Res.string.repair))
            }
        }
        if (uiState.isBringToFrontAvailable) {
            LabeledCheckbox(
                label = stringResource(Res.string.bring_to_front),
                checked = uiState.bringToFront,
                onCheckedChange = onBringToFrontChange,
            )
        }
    }
}

@Preview(widthDp = 560, heightDp = 320)
@Composable
internal fun SettingsPreview() = Clip4MoniTheme(isDark = false) {
    SettingsContent(
        uiState = SettingsUiState(bringToFront = true, isBringToFrontAvailable = true, canSave = true),
        snippetsDirectory = TextFieldState("/Users/moni/Documents/Clip4Moni"),
    )
}
