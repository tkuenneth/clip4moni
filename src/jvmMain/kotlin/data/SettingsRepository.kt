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
