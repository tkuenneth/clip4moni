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
    val enabled = !uiState.isBusy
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
