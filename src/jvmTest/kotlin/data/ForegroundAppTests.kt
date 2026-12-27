/*
 * ForegroundAppTests.kt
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

import com.thomaskuenneth.clip4moni.Helper
import com.thomaskuenneth.clip4moni.dialogs.FakeSettingsRepository
import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest

val ForegroundAppTests by testSuite {
    test("Clip4Moni comes to the front and gives way to the app before it") {
        runTest {
            val activated = mutableListOf<String>()
            val foregroundApp = foregroundApp(bringToFront = true, activated)

            val previous = foregroundApp.bringToFront()
            assertEquals("Editor", previous)
            assertEquals(listOf(Helper.PROGNAME), activated)

            foregroundApp.returnTo(previous)
            assertEquals(listOf(Helper.PROGNAME, "Editor"), activated)
        }
    }

    test("with the setting switched off no app is activated") {
        runTest {
            val activated = mutableListOf<String>()
            val foregroundApp = foregroundApp(bringToFront = false, activated)

            val previous = foregroundApp.bringToFront()
            foregroundApp.returnTo(previous)

            assertNull(previous)
            assertEquals(emptyList(), activated)
        }
    }
}

private fun TestScope.foregroundApp(bringToFront: Boolean, activated: MutableList<String>) = MacForegroundApp(
    settingsRepository = FakeSettingsRepository(Settings("/snippets", bringToFront)),
    ioDispatcher = StandardTestDispatcher(testScheduler),
    frontmostApp = { "Editor" },
    activate = activated::add,
)
