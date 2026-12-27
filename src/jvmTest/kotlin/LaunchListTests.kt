/*
 * LaunchListTests.kt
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

import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals

val LaunchListTests by testSuite {
    test("a command keeps its last word without quotes") {
        assertEquals(listOf("open", "-a", "Safari"), splitArguments("open -a Safari"))
    }

    test("a command of a single word is kept") {
        assertEquals(listOf("/usr/bin/true"), splitArguments("/usr/bin/true"))
    }

    test("quotes keep blanks together and add no empty argument") {
        assertEquals(listOf("open", "-a", "Google Chrome", "-g"), splitArguments("open -a \"Google Chrome\" -g"))
    }

    test("several blanks separate two words only once") {
        assertEquals(listOf("open", "file"), splitArguments("open  file "))
    }

    test("separators and nested menus keep their places") {
        val text = """
            One=first
            ---
            >> Outer
            Two=second
            >> Inner
            Three=third
            ..
            Four=fourth
            ..
            Five=fifth
        """.trimIndent()

        assertEquals(
            listOf(
                command("One", "first"),
                LaunchItem.Separator,
                LaunchItem.SubMenu(
                    "Outer",
                    listOf(
                        command("Two", "second"),
                        LaunchItem.SubMenu("Inner", listOf(command("Three", "third"))),
                        command("Four", "fourth"),
                    ),
                ),
                command("Five", "fifth"),
            ),
            parseLaunchList(text),
        )
    }

    test("lines without a command and surplus ends of menus are ignored") {
        assertEquals(listOf(command("One", "first")), parseLaunchList("..\n\nno command\nEmpty=\nOne=first\n"))
    }

    test("a missing list gives no entries") {
        assertEquals(emptyList(), parseLaunchList(""))
    }
}

private fun command(title: String, vararg arguments: String) = LaunchItem.Command(title, arguments.toList())
