/*
 * Main.kt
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
