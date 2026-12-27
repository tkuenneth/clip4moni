/*
 * Fakes.kt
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

import com.thomaskuenneth.clip4moni.Snippet
import com.thomaskuenneth.clip4moni.data.ClipboardRepository
import com.thomaskuenneth.clip4moni.data.DirectoryChooser
import com.thomaskuenneth.clip4moni.data.Settings
import com.thomaskuenneth.clip4moni.data.SettingsRepository
import com.thomaskuenneth.clip4moni.data.SnippetRepository
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

internal class FakeSnippetRepository(vararg initial: Pair<Snippet, String>) : SnippetRepository {
    override val snippets = MutableStateFlow(initial.map { it.first })
    val contents = initial.associate { (snippet, text) -> snippet.fileName to text }.toMutableMap()
    var canSave = true
    var reloads = 0
    var repairs = 0
    var watches = 0
    var moves = 0

    override suspend fun reload() {
        reloads++
    }

    override suspend fun readContents(snippet: Snippet) = contents.getValue(snippet.fileName)

    override suspend fun save(snippet: Snippet, contents: String): Boolean {
        if (canSave) {
            this.contents[snippet.fileName] = contents
            snippets.update { list -> list.filterNot { it.fileName == snippet.fileName } + snippet }
        }
        return canSave
    }

    override suspend fun delete(snippet: Snippet) = snippets.update { it - snippet }

    override suspend fun move(snippet: Snippet, toIndex: Int) {
        moves++
        snippets.update { list -> (list - snippet).toMutableList().apply { add(toIndex, snippet) } }
    }

    override suspend fun repair() {
        repairs++
    }

    override suspend fun watch() {
        watches++
        awaitCancellation()
    }
}

internal class FakeClipboardRepository(var text: String = "") : ClipboardRepository {
    override fun read() = text
    override fun write(text: String) {
        this.text = text
    }
}

internal class FakeSettingsRepository(initial: Settings) : SettingsRepository {
    override val settings = MutableStateFlow(initial)
    var unreadableDirectories = emptySet<String>()
    override fun save(settings: Settings) {
        this.settings.value = settings
    }

    override suspend fun isReadableDirectory(path: String) = path !in unreadableDirectories
}

internal class FakeDirectoryChooser(private val chosen: String?) : DirectoryChooser {
    var initialPath: String? = null
    override suspend fun chooseDirectory(title: String, initialPath: String): String? {
        this.initialPath = initialPath
        return chosen
    }
}
