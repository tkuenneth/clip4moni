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

import java.io.File

data class Snippet(val title: String, val fileName: String)

class FileSnippetStore(private val listFile: () -> File) {

    fun load(): List<Snippet> = FileHelper.loadFile(listFile())
        .split("\n")
        .mapNotNull { line -> parseSnippet(line.trim { it <= ' ' }) }
        .distinctBy(Snippet::fileName)

    fun save(snippets: List<Snippet>) {
        FileHelper.saveFile(listFile(), snippets.joinToString("\n") { "${it.title.length}|${it.title}|${it.fileName}" })
    }
}

private fun parseSnippet(line: String): Snippet? {
    val titleLength = line.substringBefore('|').toIntOrNull() ?: return null
    val titleAndFileName = line.substringAfter('|', missingDelimiterValue = "")
    if (titleLength !in titleAndFileName.indices) return null
    return Snippet(title = titleAndFileName.take(titleLength), fileName = titleAndFileName.drop(titleLength + 1))
}
