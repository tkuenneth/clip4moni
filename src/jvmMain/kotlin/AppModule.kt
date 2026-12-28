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
