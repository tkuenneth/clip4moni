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
