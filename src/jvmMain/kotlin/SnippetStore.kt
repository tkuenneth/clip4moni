/*
 * SnippetStore.kt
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

import java.io.File

data class Snippet(val title: String, val fileName: String)

interface SnippetStore {
    fun load(): List<Snippet>
    fun save(snippets: List<Snippet>)
}

class FileSnippetStore(private val listFile: () -> File) : SnippetStore {

    override fun load(): List<Snippet> = FileHelper.loadFile(listFile())
        .split("\n")
        .mapNotNull { line -> parseSnippet(line.trim { it <= ' ' }) }

    override fun save(snippets: List<Snippet>) {
        FileHelper.saveFile(listFile(), snippets.joinToString("\n") { Entry(it.title, it.fileName).all })
    }
}

private fun parseSnippet(line: String): Snippet? {
    val titleLength = line.substringBefore('|').toIntOrNull() ?: return null
    val titleAndFileName = line.substringAfter('|', missingDelimiterValue = "")
    if (titleLength !in titleAndFileName.indices) return null
    return Snippet(title = titleAndFileName.take(titleLength), fileName = titleAndFileName.drop(titleLength + 1))
}
