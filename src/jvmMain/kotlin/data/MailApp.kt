/*
 * MailApp.kt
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

import java.awt.Desktop
import java.io.IOException
import java.net.URI
import java.util.logging.Level
import java.util.logging.Logger

fun interface MailApp {
    fun open(uri: URI)
}

class DefaultMailApp : MailApp {
    override fun open(uri: URI) {
        try {
            Desktop.getDesktop().mail(uri)
        } catch (e: IOException) {
            LOGGER.log(Level.SEVERE, "open()", e)
        }
    }

    private companion object {
        val LOGGER: Logger = Logger.getLogger(DefaultMailApp::class.java.name)
    }
}
