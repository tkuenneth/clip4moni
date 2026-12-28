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
