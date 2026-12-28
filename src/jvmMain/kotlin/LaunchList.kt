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

sealed interface LaunchItem {
    data class Command(val title: String, val arguments: List<String>) : LaunchItem
    data class SubMenu(val title: String, val items: List<LaunchItem>) : LaunchItem
    data object Separator : LaunchItem
}

fun parseLaunchList(text: String): List<LaunchItem> {
    val root = mutableListOf<LaunchItem>()
    val menus = mutableListOf(root)
    for (line in text.lines().map(String::trim)) {
        when {
            line.startsWith("---") -> menus.last().add(LaunchItem.Separator)

            line == ".." -> if (menus.size > 1) menus.removeAt(menus.lastIndex)

            line.startsWith(">> ") -> {
                val items = mutableListOf<LaunchItem>()
                menus.last().add(LaunchItem.SubMenu(title = line.substring(3), items = items))
                menus.add(items)
            }

            else -> {
                val entry = line.split("=").dropLastWhile(String::isEmpty)
                if (entry.size == 2) {
                    menus.last().add(LaunchItem.Command(title = entry[0], arguments = splitArguments(entry[1])))
                }
            }
        }
    }
    return root
}

fun splitArguments(command: String): List<String> {
    val arguments = mutableListOf<String>()
    var current: StringBuilder? = null
    var quoted = false
    for (char in command) {
        when {
            char == '"' -> {
                quoted = !quoted
                current = current ?: StringBuilder()
            }

            char == ' ' && !quoted -> {
                current?.let { arguments += it.toString() }
                current = null
            }

            else -> current = (current ?: StringBuilder()).append(char)
        }
    }
    current?.let { arguments += it.toString() }
    return arguments
}
