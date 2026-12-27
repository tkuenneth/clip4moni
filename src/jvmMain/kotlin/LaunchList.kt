/*
 * LaunchList.kt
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
