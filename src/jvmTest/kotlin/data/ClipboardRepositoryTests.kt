/*
 * ClipboardRepositoryTests.kt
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

import de.infix.testBalloon.framework.core.testSuite
import java.awt.datatransfer.Clipboard
import java.awt.datatransfer.ClipboardOwner
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.Transferable
import java.awt.datatransfer.UnsupportedFlavorException
import java.io.InputStream
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private const val RTF = "{\\rtf1 Hello}"

val ClipboardRepositoryTests by testSuite {
    test("text comes back as it was written") {
        val repository = SystemClipboardRepository(Clipboard("test"))

        repository.write("Gr\u00fc\u00dfe\naus N\u00fcrnberg")

        assertEquals("Gr\u00fc\u00dfe\naus N\u00fcrnberg", repository.read())
    }

    test("an empty clipboard is an empty text") {
        assertEquals("", SystemClipboardRepository(Clipboard("test")).read())
    }

    test("a clipboard in use by another program is empty and does not stop the app") {
        val repository = SystemClipboardRepository(object : Clipboard("test") {
            override fun getContents(requestor: Any?) = error("in use")
            override fun setContents(contents: Transferable, owner: ClipboardOwner?) = error("in use")
        })

        repository.write("text")

        assertEquals("", repository.read())
    }

    test("rich text is offered as rich text only") {
        val clipboard = Clipboard("test")

        SystemClipboardRepository(clipboard).write(RTF)

        val rtf = DataFlavor("text/rtf")
        assertTrue(clipboard.isDataFlavorAvailable(rtf))
        assertFalse(clipboard.isDataFlavorAvailable(DataFlavor.stringFlavor))
        assertEquals(RTF, (clipboard.getData(rtf) as InputStream).reader().readText())
        assertFailsWith<UnsupportedFlavorException> { clipboard.getContents(null).getTransferData(DataFlavor.stringFlavor) }
    }
}
