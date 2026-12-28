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
