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
