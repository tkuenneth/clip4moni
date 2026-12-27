/*
 * SnippetListDialog.kt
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.thomaskuenneth.clip4moni.Snippet
import com.thomaskuenneth.clip4moni.generated.resources.Res
import com.thomaskuenneth.clip4moni.generated.resources.copy
import com.thomaskuenneth.clip4moni.generated.resources.delete
import com.thomaskuenneth.clip4moni.generated.resources.edit
import com.thomaskuenneth.clip4moni.generated.resources.move_down
import com.thomaskuenneth.clip4moni.generated.resources.move_up
import org.jetbrains.compose.resources.stringResource

@Composable
fun SnippetListDialog(viewModel: SnippetListViewModel, onClose: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SnippetListContent(
        uiState = uiState,
        onSelect = viewModel::select,
        onMoveUp = viewModel::moveUp,
        onMoveDown = viewModel::moveDown,
        onEdit = viewModel::edit,
        onDelete = viewModel::delete,
        onCopy = viewModel::copy,
        onClose = onClose,
    )
}

@Composable
private fun SnippetListContent(
    uiState: SnippetListUiState,
    onSelect: (Snippet) -> Unit = {},
    onMoveUp: (Snippet) -> Unit = {},
    onMoveDown: (Snippet) -> Unit = {},
    onEdit: (Snippet) -> Unit = {},
    onDelete: (Snippet) -> Unit = {},
    onCopy: (Snippet) -> Unit = {},
    onClose: () -> Unit = {},
) {
    DialogLayout(buttons = { OkButton(onClick = onClose) }) {
        Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            SnippetList(uiState = uiState, onSelect = onSelect, modifier = Modifier.weight(1f).fillMaxHeight())
            Column {
                val selected = uiState.selected
                ListAction(stringResource(Res.string.move_up), selected.takeIf { uiState.canMoveUp }, onMoveUp)
                ListAction(stringResource(Res.string.move_down), selected.takeIf { uiState.canMoveDown }, onMoveDown)
                ListAction(stringResource(Res.string.edit), selected, onEdit)
                ListAction(stringResource(Res.string.delete), selected, onDelete)
                ListAction(stringResource(Res.string.copy), selected, onCopy)
            }
        }
    }
}

@Composable
private fun ListAction(label: String, snippet: Snippet?, action: (Snippet) -> Unit) {
    TextButton(
        onClick = { snippet?.let(action) },
        shapes = ButtonDefaults.shapes(),
        enabled = snippet != null,
    ) {
        Text(label)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SnippetList(uiState: SnippetListUiState, onSelect: (Snippet) -> Unit, modifier: Modifier = Modifier) {
    val listState = rememberLazyListState()
    Box(modifier = modifier) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
        ) {
            itemsIndexed(uiState.snippets, contentType = { _, _ -> Snippet::class }) { index, snippet ->
                SegmentedListItem(
                    selected = index == uiState.selectedIndex,
                    onClick = { onSelect(snippet) },
                    shapes = ListItemDefaults.segmentedShapes(index = index, count = uiState.snippets.size),
                    colors = ListItemDefaults.segmentedColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
                ) {
                    Text(text = snippet.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        VerticalScrollbar(
            adapter = rememberScrollbarAdapter(listState),
            modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
        )
    }
}

private val previewUiState = SnippetListUiState(
    snippets = listOf(
        "Anschrift", "Grußformel", "Signatur für E-Mails", "Bankverbindung", "Antwort auf Terminanfragen",
        "Wegbeschreibung zum Büro", "Kurzbiografie", "Lizenztext", "Abwesenheitsnotiz",
    ).mapIndexed { index, title -> Snippet(title, fileName = index.toString()) },
    selectedIndex = 1,
)

@Preview(widthDp = 560, heightDp = 480)
@Composable
internal fun SnippetListPreview() = Clip4MoniTheme(isDark = false) { SnippetListContent(previewUiState) }

@Preview(widthDp = 560, heightDp = 480)
@Composable
internal fun SnippetListDarkPreview() = Clip4MoniTheme(isDark = true) { SnippetListContent(previewUiState) }
