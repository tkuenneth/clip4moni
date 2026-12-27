/*
 * ClipboardRepository.kt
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

import java.awt.datatransfer.Clipboard
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.StringSelection
import java.awt.datatransfer.Transferable
import java.awt.datatransfer.UnsupportedFlavorException
import java.io.ByteArrayInputStream
import java.io.IOException
import java.util.logging.Level
import java.util.logging.Logger

interface ClipboardRepository {
    fun read(): String
    fun write(text: String)
}

class SystemClipboardRepository(private val clipboard: Clipboard) : ClipboardRepository {

    override fun read(): String = try {
        val contents = clipboard.getContents(null)
        contents?.transferDataFlavors
            ?.firstOrNull { it.isMimeTypeEqual(PLAIN_TEXT) }
            ?.getReaderForText(contents)
            ?.use { it.readText() }
            .orEmpty()
    } catch (e: IllegalStateException) {
        unreadable(e)
    } catch (e: UnsupportedFlavorException) {
        unreadable(e)
    } catch (e: IOException) {
        unreadable(e)
    }

    override fun write(text: String) {
        try {
            clipboard.setContents(if (text.startsWith(RTF_START)) RtfSelection(text) else StringSelection(text), null)
        } catch (e: IllegalStateException) {
            LOGGER.log(Level.SEVERE, "write()", e)
        }
    }

    private fun unreadable(e: Exception): String {
        LOGGER.log(Level.SEVERE, "read()", e)
        return ""
    }

    private companion object {
        val LOGGER: Logger = Logger.getLogger(SystemClipboardRepository::class.java.name)
        const val PLAIN_TEXT = "text/plain"
        const val RTF_START = "{\\rtf1"
    }
}

private class RtfSelection(private val text: String) : Transferable {
    override fun getTransferDataFlavors() = arrayOf(RTF)
    override fun isDataFlavorSupported(flavor: DataFlavor) = flavor == RTF
    override fun getTransferData(flavor: DataFlavor): Any {
        if (!isDataFlavorSupported(flavor)) throw UnsupportedFlavorException(flavor)
        return ByteArrayInputStream(text.toByteArray(Charsets.US_ASCII))
    }

    private companion object {
        val RTF = DataFlavor("text/rtf")
    }
}
