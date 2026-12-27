/*
 * AppModuleTests.kt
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

import com.thomaskuenneth.clip4moni.data.InMemoryPreferences
import com.thomaskuenneth.clip4moni.data.SettingsRepository
import com.thomaskuenneth.clip4moni.data.SnippetRepository
import de.infix.testBalloon.framework.core.testSuite
import java.io.File
import java.nio.file.Files
import java.util.prefs.Preferences
import kotlin.test.assertEquals
import org.koin.dsl.koinApplication
import org.koin.dsl.module

val AppModuleTests by testSuite {
    test("the settings stay where the released versions stored them") {
        assertEquals("com.thomaskuenneth.clip4moni.Clip4Moni", PREFERENCES_NODE)
    }

    test("a snippets folder that does not exist yet is created") {
        val parent = Files.createTempDirectory("clip4moni").toFile()
        val application = koinApplication {
            modules(appModule, module { single<Preferences> { InMemoryPreferences() } })
        }
        try {
            val settings = application.koin.get<SettingsRepository>()
            settings.save(settings.settings.value.copy(snippetsDirectory = File(parent, "new/folder").path))
            val repository = application.koin.get<SnippetRepository>()

            repository.save(Snippet("Title", "1"), "text")

            assertEquals("text", repository.readContents(Snippet("Title", "1")))
        } finally {
            application.close()
            parent.deleteRecursively()
        }
    }
}
