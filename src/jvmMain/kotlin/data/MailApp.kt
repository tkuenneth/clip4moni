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
