/*
 * SnippetRepository.kt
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
package com.thomaskuenneth.clip4moni.data

import com.thomaskuenneth.clip4moni.FileHelper
import com.thomaskuenneth.clip4moni.FileSnippetStore
import com.thomaskuenneth.clip4moni.Helper
import com.thomaskuenneth.clip4moni.Snippet
import java.io.File
import java.io.IOException
import java.nio.file.InvalidPathException
import java.nio.file.StandardWatchEventKinds.ENTRY_CREATE
import java.nio.file.StandardWatchEventKinds.ENTRY_DELETE
import java.nio.file.StandardWatchEventKinds.ENTRY_MODIFY
import java.util.logging.Level
import java.util.logging.Logger
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

interface SnippetRepository {
    val snippets: StateFlow<List<Snippet>>
    suspend fun reload()
    suspend fun readContents(snippet: Snippet): String
    suspend fun save(snippet: Snippet, contents: String): Boolean
    suspend fun delete(snippet: Snippet)
    suspend fun move(snippet: Snippet, offset: Int)
    suspend fun repair()
    suspend fun watch()
}

class FileSnippetRepository(
    private val directory: () -> File,
    private val ioDispatcher: CoroutineDispatcher,
) : SnippetRepository {

    private val store = FileSnippetStore { File(directory(), Helper.LISTNAME) }
    private val mutex = Mutex()

    private val _snippets = MutableStateFlow(store.load())
    override val snippets: StateFlow<List<Snippet>> = _snippets.asStateFlow()

    override suspend fun reload() = exclusively { _snippets.value = store.load() }

    override suspend fun readContents(snippet: Snippet): String =
        withContext(ioDispatcher) { FileHelper.loadFile(fileOf(snippet)) }

    override suspend fun save(snippet: Snippet, contents: String): Boolean = exclusively {
        val saved = FileHelper.saveFile(fileOf(snippet), contents)
        if (saved) {
            val index = indexOf(snippet)
            update { if (index < 0) add(snippet) else set(index, snippet) }
        }
        saved
    }

    override suspend fun delete(snippet: Snippet) = exclusively {
        val index = indexOf(snippet)
        if (index >= 0) {
            fileOf(snippet).delete()
            update { removeAt(index) }
        }
    }

    override suspend fun move(snippet: Snippet, offset: Int) = exclusively {
        val index = indexOf(snippet)
        val target = index + offset
        if (index >= 0 && target in _snippets.value.indices) {
            update { add(target, removeAt(index)) }
        }
    }

    override suspend fun repair() = exclusively {
        val files = directory().listFiles().orEmpty()
            .filter { it.isFile && it.name != Helper.LISTNAME && FileHelper.hasMagic(it) }
            .sortedBy(File::getName)
        update {
            clear()
            files.forEachIndexed { index, file -> add(Snippet(title = "#${index + 1}", fileName = file.name)) }
        }
    }

    override suspend fun watch() = withContext(ioDispatcher) {
        try {
            val path = directory().toPath()
            path.fileSystem.newWatchService().use { service ->
                path.register(service, ENTRY_CREATE, ENTRY_DELETE, ENTRY_MODIFY)
                while (true) {
                    val key = runInterruptible { service.take() }
                    if (key.pollEvents().any { it.context().toString() == Helper.LISTNAME }) {
                        reload()
                    }
                    key.reset()
                }
            }
        } catch (e: IOException) {
            LOGGER.log(Level.SEVERE, "watch()", e)
        } catch (e: InvalidPathException) {
            LOGGER.log(Level.SEVERE, "watch()", e)
        }
    }

    private fun fileOf(snippet: Snippet) = File(directory(), snippet.fileName)

    private fun indexOf(snippet: Snippet) = _snippets.value.indexOfFirst { it.fileName == snippet.fileName }

    private fun update(change: MutableList<Snippet>.() -> Unit) {
        val changed = _snippets.value.toMutableList().apply(change)
        store.save(changed)
        _snippets.value = changed
    }

    private suspend fun <T> exclusively(block: () -> T): T =
        mutex.withLock { withContext(ioDispatcher) { block() } }

    private companion object {
        val LOGGER: Logger = Logger.getLogger(FileSnippetRepository::class.java.name)
    }
}
