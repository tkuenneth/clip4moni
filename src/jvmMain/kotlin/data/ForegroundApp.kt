/*
 * ForegroundApp.kt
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
