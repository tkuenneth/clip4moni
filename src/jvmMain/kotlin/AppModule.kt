/*
 * AppModule.kt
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

import com.thomaskuenneth.clip4moni.data.ClipboardRepository
import com.thomaskuenneth.clip4moni.data.DefaultMailApp
import com.thomaskuenneth.clip4moni.data.DirectoryChooser
import com.thomaskuenneth.clip4moni.data.FileSnippetRepository
import com.thomaskuenneth.clip4moni.data.ForegroundApp
import com.thomaskuenneth.clip4moni.data.MacForegroundApp
import com.thomaskuenneth.clip4moni.data.MailApp
import com.thomaskuenneth.clip4moni.data.NativeDirectoryChooser
import com.thomaskuenneth.clip4moni.data.PreferencesSettingsRepository
import com.thomaskuenneth.clip4moni.data.SettingsRepository
import com.thomaskuenneth.clip4moni.data.SnippetRepository
import com.thomaskuenneth.clip4moni.data.SystemClipboardRepository
import com.thomaskuenneth.clip4moni.data.UnmanagedForegroundApp
import com.thomaskuenneth.clip4moni.dialogs.AboutViewModel
import com.thomaskuenneth.clip4moni.dialogs.EntryViewModel
import com.thomaskuenneth.clip4moni.dialogs.ReplaceViewModel
import com.thomaskuenneth.clip4moni.dialogs.SettingsViewModel
import com.thomaskuenneth.clip4moni.dialogs.ShowContentsViewModel
import com.thomaskuenneth.clip4moni.dialogs.SnippetListViewModel
import java.awt.Toolkit
import java.io.File
import java.io.IOException
import java.util.logging.Level
import java.util.logging.Logger
import java.util.prefs.Preferences
import kotlinx.coroutines.Dispatchers
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

const val PREFERENCES_NODE = "com.thomaskuenneth.clip4moni.Clip4Moni"

private val LOGGER = Logger.getLogger("com.thomaskuenneth.clip4moni.AppModule")

val appModule = module {
    single<Preferences> { Preferences.userRoot().node(PREFERENCES_NODE) }
    single<SettingsRepository> {
        PreferencesSettingsRepository(get(), File(Helper.getLibraryDir(), Helper.PROGNAME).path, Dispatchers.IO)
    }
    single<SnippetRepository> {
        val settingsRepository = get<SettingsRepository>()
        FileSnippetRepository(
            directory = { File(settingsRepository.settings.value.snippetsDirectory).apply { mkdirs() } },
            ioDispatcher = Dispatchers.IO,
        )
    }
    single<ClipboardRepository> { SystemClipboardRepository(Toolkit.getDefaultToolkit().systemClipboard) }
    single<ForegroundApp> {
        if (Helper.isMacOSX()) MacForegroundApp(get(), Dispatchers.IO) else UnmanagedForegroundApp
    }
    single<DirectoryChooser> { NativeDirectoryChooser() }
    single<MailApp> { DefaultMailApp() }
    single {
        TrayViewModel(
            snippetRepository = get(),
            settingsRepository = get(),
            clipboardRepository = get(),
            foregroundApp = get(),
            launchItems = parseLaunchList(
                FileHelper.loadFile(File(System.getProperty("user.home"), "LaunchList.txt"))
            ),
            startProgram = ::startProgram,
        )
    }
    viewModel { SnippetListViewModel(get(), get()) }
    viewModel { (snippet: Snippet?, clipboardText: String) -> EntryViewModel(get(), snippet, clipboardText) }
    viewModel { SettingsViewModel(get(), get(), get(), isMac = Helper.isMacOSX()) }
    viewModel { (contents: String) -> ShowContentsViewModel(contents) }
    viewModel { (contents: String) -> ReplaceViewModel(contents) }
    viewModel { AboutViewModel(systemInfo()) }
}

private fun startProgram(arguments: List<String>) {
    try {
        ProcessBuilder(arguments).start()
    } catch (e: IOException) {
        LOGGER.log(Level.SEVERE, "startProgram()", e)
    }
}
