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
