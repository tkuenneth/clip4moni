/*
 * SettingsRepositoryTests.kt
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

import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals

private const val DEFAULT_DIRECTORY = "/default"

val SettingsRepositoryTests by testSuite {
    test("without stored values the defaults apply") {
        assertEquals(Settings(DEFAULT_DIRECTORY, bringToFront = true), repository(InMemoryPreferences()).settings.value)
    }

    test("settings stored by an earlier version are read") {
        val preferences = InMemoryPreferences().apply {
            put("SnippetsDir", "/snippets")
            putBoolean("MacOSXWorkaround", false)
        }

        assertEquals(Settings("/snippets", bringToFront = false), repository(preferences).settings.value)
    }

    test("saved settings are published and stored") {
        val preferences = InMemoryPreferences()
        val repository = repository(preferences)
        val settings = Settings("/other", bringToFront = false)

        repository.save(settings)

        assertEquals(settings, repository.settings.value)
        assertEquals(settings, repository(preferences).settings.value)
    }
}

private fun repository(preferences: InMemoryPreferences) =
    PreferencesSettingsRepository(preferences, DEFAULT_DIRECTORY)
