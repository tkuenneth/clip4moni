/*
 * MailUriHandlerTests.kt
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
package com.thomaskuenneth.clip4moni.dialogs

import androidx.compose.ui.platform.UriHandler
import de.infix.testBalloon.framework.core.testSuite
import java.net.URI
import kotlin.test.assertEquals

val MailUriHandlerTests by testSuite {
    test("mail addresses open in the mail app and all other links in the browser") {
        val browsed = mutableListOf<String>()
        val mailed = mutableListOf<URI>()
        val browser = object : UriHandler {
            override fun openUri(uri: String) {
                browsed += uri
            }
        }
        val handler = MailUriHandler(browser, mailApp = { mailed += it })

        handler.openUri("mailto:$MAIL_ADDRESS")
        handler.openUri(SOURCE_CODE_URL)

        assertEquals(listOf(URI("mailto:$MAIL_ADDRESS")), mailed)
        assertEquals(listOf(SOURCE_CODE_URL), browsed)
    }
}
