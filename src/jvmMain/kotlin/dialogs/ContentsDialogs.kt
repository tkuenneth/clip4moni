/*
 * ContentsDialogs.kt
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

import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.thomaskuenneth.clip4moni.generated.resources.Res
import com.thomaskuenneth.clip4moni.generated.resources.cancel
import com.thomaskuenneth.clip4moni.generated.resources.close
import com.thomaskuenneth.clip4moni.generated.resources.decode
import com.thomaskuenneth.clip4moni.generated.resources.invalid_expression
import com.thomaskuenneth.clip4moni.generated.resources.invalid_replacement
import com.thomaskuenneth.clip4moni.generated.resources.replace
import com.thomaskuenneth.clip4moni.generated.resources.replace_from
import com.thomaskuenneth.clip4moni.generated.resources.replace_to
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun ShowContentsDialog(viewModel: ShowContentsViewModel, onClose: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ShowContentsContent(uiState = uiState, onDecodedChange = viewModel::setDecoded, onClose = onClose)
}

@Composable
private fun ShowContentsContent(
    uiState: ShowContentsUiState,
    onDecodedChange: (Boolean) -> Unit = {},
    onClose: () -> Unit = {},
) {
    DialogLayout(buttons = { DismissButton(Res.string.close, onClick = onClose) }) {
        LabeledCheckbox(
            label = stringResource(Res.string.decode),
            checked = uiState.isDecoded,
            onCheckedChange = onDecodedChange,
        )
        val scrollState = rememberScrollState()
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            SelectionContainer(modifier = Modifier.fillMaxSize().padding(end = 16.dp).verticalScroll(scrollState)) {
                Text(uiState.text)
            }
            VerticalScrollbar(
                adapter = rememberScrollbarAdapter(scrollState),
                modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
            )
        }
    }
}

@Composable
fun ReplaceDialog(viewModel: ReplaceViewModel, onReplaced: (String) -> Unit, onClose: () -> Unit) {
    val error by viewModel.error.collectAsStateWithLifecycle()
    ReplaceContent(
        error = error,
        expression = viewModel.expression,
        replacement = viewModel.replacement,
        onReplace = { viewModel.replace()?.let(onReplaced) },
        onCancel = onClose,
    )
}

@Composable
private fun ReplaceContent(
    error: ReplaceError?,
    expression: TextFieldState,
    replacement: TextFieldState,
    onReplace: () -> Unit = {},
    onCancel: () -> Unit = {},
) {
    DialogLayout(
        buttons = {
            DismissButton(Res.string.cancel, onClick = onCancel)
            ConfirmButton(Res.string.replace, onClick = onReplace)
        },
    ) {
        ReplaceField(
            state = expression,
            label = Res.string.replace_from,
            errorText = Res.string.invalid_expression.takeIf { error == ReplaceError.Expression },
            onDone = onReplace,
        )
        ReplaceField(
            state = replacement,
            label = Res.string.replace_to,
            errorText = Res.string.invalid_replacement.takeIf { error == ReplaceError.Replacement },
            onDone = onReplace,
        )
    }
}

@Composable
private fun ReplaceField(
    state: TextFieldState,
    label: StringResource,
    errorText: StringResource?,
    onDone: () -> Unit,
) {
    TextField(
        state = state,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(stringResource(label)) },
        supportingText = errorText?.let { { Text(stringResource(it)) } },
        isError = errorText != null,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        onKeyboardAction = { onDone() },
        lineLimits = TextFieldLineLimits.SingleLine,
        shape = TextFieldDefaults.roundedShape,
        colors = TextFieldDefaults.tonalColors(),
    )
}

@Preview(widthDp = 560, heightDp = 480)
@Composable
internal fun ShowContentsPreview() = Clip4MoniTheme(isDark = false) {
    ShowContentsContent(ShowContentsUiState(text = "Gr\\u00fc\\u00dfe aus N\\u00fcrnberg", isDecoded = false))
}

@Preview(widthDp = 560, heightDp = 320)
@Composable
internal fun ReplacePreview() = Clip4MoniTheme(isDark = false) {
    ReplaceContent(
        error = ReplaceError.Expression,
        expression = TextFieldState("(Montag"),
        replacement = TextFieldState("Dienstag"),
    )
}
