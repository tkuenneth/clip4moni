/*
 * SettingsRepository.kt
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

import java.io.File
import java.util.prefs.Preferences
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

data class Settings(val snippetsDirectory: String, val bringToFront: Boolean)

interface SettingsRepository {
    val settings: StateFlow<Settings>
    fun save(settings: Settings)
    suspend fun isReadableDirectory(path: String): Boolean
}

class PreferencesSettingsRepository(
    private val preferences: Preferences,
    defaultSnippetsDirectory: String,
    private val ioDispatcher: CoroutineDispatcher,
) : SettingsRepository {

    private val _settings = MutableStateFlow(
        Settings(
            snippetsDirectory = preferences.get(SNIPPETS_DIRECTORY, defaultSnippetsDirectory),
            bringToFront = preferences.getBoolean(BRING_TO_FRONT, true),
        )
    )
    override val settings: StateFlow<Settings> = _settings.asStateFlow()

    override fun save(settings: Settings) {
        preferences.put(SNIPPETS_DIRECTORY, settings.snippetsDirectory)
        preferences.putBoolean(BRING_TO_FRONT, settings.bringToFront)
        _settings.value = settings
    }

    override suspend fun isReadableDirectory(path: String): Boolean = withContext(ioDispatcher) {
        File(path).run { isDirectory && canRead() }
    }

    private companion object {
        const val SNIPPETS_DIRECTORY = "SnippetsDir"
        const val BRING_TO_FRONT = "MacOSXWorkaround"
    }
}
