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
import com.thomaskuenneth.clip4moni.MacHelp
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

interface ForegroundApp {
    suspend fun bringToFront(): String?
    suspend fun returnTo(previousApp: String?)
}

object UnmanagedForegroundApp : ForegroundApp {
    override suspend fun bringToFront(): String? = null
    override suspend fun returnTo(previousApp: String?) = Unit
}

class MacForegroundApp(
    private val settingsRepository: SettingsRepository,
    private val ioDispatcher: CoroutineDispatcher,
    private val frontmostApp: () -> String? = MacHelp::getFrontmostApp,
    private val activate: (String) -> Unit = MacHelp::activateApp,
) : ForegroundApp {

    override suspend fun bringToFront(): String? = withContext(ioDispatcher) {
        if (settingsRepository.settings.value.bringToFront) {
            frontmostApp().also { activate(Helper.PROGNAME) }
        } else {
            null
        }
    }

    override suspend fun returnTo(previousApp: String?) = withContext(ioDispatcher) {
        if (previousApp != null) activate(previousApp)
    }
}
