/*
 * TrayMenu.kt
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

import androidx.compose.runtime.Composable
import androidx.compose.ui.window.MenuScope

interface TrayActions {
    fun copySnippet(snippet: Snippet)
    fun runPlugin(name: String)
    fun launch(arguments: List<String>)
    fun addFromClipboard()
    fun editList()
    fun showInfo()
    fun showSettings()
}

@Composable
fun MenuScope.TrayMenu(uiState: TrayUiState, actions: TrayActions, onQuit: () -> Unit) {
    val enabled = !uiState.isDialogOpen
    uiState.snippets.forEach { snippet ->
        Item(snippet.title, enabled = enabled, onClick = { actions.copySnippet(snippet) })
    }
    if (uiState.snippets.isNotEmpty()) {
        Separator()
    }
    Menu(Messages.MI_CLIPBOARD, enabled = enabled) {
        PluginManager.getPlugins().forEachIndexed { index, name ->
            if (index == PluginManager.SEPARATOR_POSITION) {
                Separator()
            }
            Item(name, onClick = { actions.runPlugin(name) })
        }
    }
    Separator()
    Item(Messages.MI_GETFROMCLIPBOARD, enabled = enabled, onClick = actions::addFromClipboard)
    Item(Messages.MI_EDITLIST, enabled = enabled, onClick = actions::editList)
    Separator()
    Item(Messages.MI_INFO, enabled = enabled, onClick = actions::showInfo)
    Item(Messages.MI_SETTINGS, enabled = enabled, onClick = actions::showSettings)
    if (uiState.launchItems.isNotEmpty()) {
        Menu(Messages.MI_LAUNCH, enabled = enabled) {
            LaunchItems(uiState.launchItems, actions)
        }
    }
    Separator()
    Item(Messages.MI_QUIT, onClick = onQuit)
}

@Composable
private fun MenuScope.LaunchItems(items: List<LaunchItem>, actions: TrayActions) {
    items.forEach { item ->
        when (item) {
            is LaunchItem.Command -> Item(item.title, onClick = { actions.launch(item.arguments) })
            is LaunchItem.SubMenu -> Menu(item.title) { LaunchItems(item.items, actions) }
            LaunchItem.Separator -> Separator()
        }
    }
}
