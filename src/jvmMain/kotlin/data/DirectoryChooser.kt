/*
 * DirectoryChooser.kt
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

import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.FileKitDialogException
import io.github.vinceglb.filekit.dialogs.FileKitDialogSettings
import io.github.vinceglb.filekit.dialogs.openDirectoryPicker
import io.github.vinceglb.filekit.path
import java.util.logging.Level
import java.util.logging.Logger

interface DirectoryChooser {
    suspend fun chooseDirectory(title: String, initialPath: String): String?
}

class NativeDirectoryChooser : DirectoryChooser {
    override suspend fun chooseDirectory(title: String, initialPath: String): String? = try {
        FileKit.openDirectoryPicker(
            directory = PlatformFile(initialPath),
            dialogSettings = FileKitDialogSettings(title = title),
        )?.path
    } catch (e: FileKitDialogException) {
        LOGGER.log(Level.SEVERE, "chooseDirectory()", e)
        null
    }

    private companion object {
        val LOGGER: Logger = Logger.getLogger(NativeDirectoryChooser::class.java.name)
    }
}
