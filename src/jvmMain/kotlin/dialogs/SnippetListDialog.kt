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
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.thomaskuenneth.clip4moni.Snippet
import com.thomaskuenneth.clip4moni.generated.resources.Res
import com.thomaskuenneth.clip4moni.generated.resources.close
import com.thomaskuenneth.clip4moni.generated.resources.copy
import com.thomaskuenneth.clip4moni.generated.resources.delete
import com.thomaskuenneth.clip4moni.generated.resources.edit
import com.thomaskuenneth.clip4moni.generated.resources.ic_drag_handle
import com.thomaskuenneth.clip4moni.generated.resources.move_down
import com.thomaskuenneth.clip4moni.generated.resources.move_up
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

@Composable
fun SnippetListDialog(viewModel: SnippetListViewModel, onClose: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SnippetListContent(
        uiState = uiState,
        onSelect = viewModel::select,
        onMove = viewModel::move,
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
    onMove: (Snippet, Int) -> Unit = { _, _ -> },
    onEdit: (Snippet) -> Unit = {},
    onDelete: (Snippet) -> Unit = {},
    onCopy: (Snippet) -> Unit = {},
    onClose: () -> Unit = {},
) {
    DialogLayout(buttons = { DismissButton(Res.string.close, onClick = onClose) }) {
        Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            SnippetList(
                uiState = uiState,
                onSelect = onSelect,
                onMove = onMove,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            Column {
                val selected = uiState.selected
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
private fun SnippetList(
    uiState: SnippetListUiState,
    onSelect: (Snippet) -> Unit,
    onMove: (Snippet, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    var snippets by remember(uiState.snippets) { mutableStateOf(uiState.snippets) }
    val reorderableState = rememberReorderableLazyListState(listState) { from, to ->
        snippets = snippets.toMutableList().apply { add(to.index, removeAt(from.index)) }
    }
    val motionScheme = MaterialTheme.motionScheme
    Box(modifier = modifier) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
        ) {
            itemsIndexed(
                items = snippets,
                key = { _, snippet -> snippet.fileName },
                contentType = { _, _ -> Snippet::class },
            ) { index, snippet ->
                ReorderableItem(
                    state = reorderableState,
                    key = snippet.fileName,
                    animateItemModifier = Modifier.animateItem(
                        fadeInSpec = motionScheme.defaultEffectsSpec(),
                        placementSpec = motionScheme.defaultSpatialSpec(),
                        fadeOutSpec = motionScheme.defaultEffectsSpec(),
                    ),
                ) {
                    val interactionSource = remember { MutableInteractionSource() }
                    val onDropped by rememberUpdatedState { onMove(snippet, snippets.indexOf(snippet)) }
                    SegmentedListItem(
                        selected = snippet.fileName == uiState.selected?.fileName,
                        onClick = { onSelect(snippet) },
                        shapes = ListItemDefaults.segmentedShapes(index = index, count = snippets.size),
                        modifier = Modifier.moveActions(index, snippets.lastIndex) { onMove(snippet, it) },
                        trailingContent = {
                            IconButton(
                                onClick = {},
                                shapes = IconButtonDefaults.shapes(),
                                modifier = Modifier
                                    .pointerHoverIcon(PointerIcon.Hand)
                                    .draggableHandle(
                                        interactionSource = interactionSource,
                                        onDragStopped = { onDropped() },
                                    )
                                    .focusProperties { canFocus = false }
                                    .clearAndSetSemantics { testTag = DRAG_HANDLE_TAG },
                            ) {
                                Icon(painterResource(Res.drawable.ic_drag_handle), contentDescription = null)
                            }
                        },
                        colors = ListItemDefaults.segmentedColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        ),
                        interactionSource = interactionSource,
                    ) {
                        Text(text = snippet.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        VerticalScrollbar(
            adapter = rememberScrollbarAdapter(listState),
            modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
        )
    }
}

@Composable
private fun Modifier.moveActions(index: Int, lastIndex: Int, onMove: (Int) -> Unit): Modifier {
    val moveUp = stringResource(Res.string.move_up)
    val moveDown = stringResource(Res.string.move_down)
    return semantics {
        customActions = buildList {
            if (index > 0) add(CustomAccessibilityAction(moveUp) { onMove(index - 1); true })
            if (index < lastIndex) add(CustomAccessibilityAction(moveDown) { onMove(index + 1); true })
        }
    }
}

internal const val DRAG_HANDLE_TAG = "drag_handle"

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
