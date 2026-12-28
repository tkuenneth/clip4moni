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
import com.thomaskuenneth.clip4moni.data.MailApp
import java.net.URI

class MailUriHandler(private val browser: UriHandler, private val mailApp: MailApp) : UriHandler {
    override fun openUri(uri: String) {
        if (uri.startsWith("mailto:")) mailApp.open(URI(uri)) else browser.openUri(uri)
    }
}
