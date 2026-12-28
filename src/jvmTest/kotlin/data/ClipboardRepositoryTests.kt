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
