/*
 * MailUriHandler.kt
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
import com.thomaskuenneth.clip4moni.data.MailApp
import java.net.URI

class MailUriHandler(private val browser: UriHandler, private val mailApp: MailApp) : UriHandler {
    override fun openUri(uri: String) {
        if (uri.startsWith("mailto:")) mailApp.open(URI(uri)) else browser.openUri(uri)
    }
}
