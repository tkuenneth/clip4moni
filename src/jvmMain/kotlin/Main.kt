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

import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.window.Tray
import androidx.compose.ui.window.application
import androidx.compose.ui.window.isTraySupported
import com.thomaskuenneth.clip4moni.dialogs.AppDialogs
import com.thomaskuenneth.clip4moni.generated.resources.Res
import com.thomaskuenneth.clip4moni.generated.resources.tray_icon
import java.awt.Taskbar
import java.util.logging.Level
import java.util.logging.Logger
import javax.imageio.ImageIO
import kotlin.system.exitProcess
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import org.koin.core.context.startKoin

private const val PROGRAM_ICON = "/com/thomaskuenneth/clip4moni/graphics/logo.png"

fun main() {
    System.setProperty("apple.awt.application.appearance", "system")
    if (!isTraySupported) {
        Logger.getLogger("com.thomaskuenneth.clip4moni.Main").log(Level.SEVERE, "system tray not supported")
        exitProcess(1)
    }
    setupTaskbar()
    startKoin { modules(appModule) }
    application {
        val viewModel = koinInject<TrayViewModel>()
        val uiState by viewModel.uiState.collectAsState()
        SideEffect(viewModel) { viewModel.initialize() }
        Tray(
            icon = painterResource(Res.drawable.tray_icon),
            tooltip = Helper.PROGNAME,
            onAction = viewModel::editList,
        ) {
            TrayMenu(uiState = uiState, actions = viewModel, onQuit = ::exitApplication)
        }
        AppDialogs(dialog = uiState.dialog, onReplaced = viewModel::onReplaced, onClose = viewModel::closeDialog)
    }
}

private fun setupTaskbar() {
    if (Taskbar.isTaskbarSupported() && Taskbar.getTaskbar().isSupported(Taskbar.Feature.ICON_IMAGE)) {
        Taskbar.getTaskbar().iconImage = ImageIO.read(TrayViewModel::class.java.getResource(PROGRAM_ICON))
    }
}
