/*
 * ShippedLicenseTests.kt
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
package com.thomaskuenneth.clip4moni

import com.mikepenz.aboutlibraries.Libs
import com.mikepenz.aboutlibraries.util.withJson
import de.infix.testBalloon.framework.core.testSuite
import java.io.File
import kotlin.test.assertEquals

val ShippedLicenseTests by testSuite {
    test("the licences page lists the ThreeTen backport code inside the Kotlin libraries with its own licence text") {
        val page = Libs.Builder()
            .withJson(File("src/jvmMain/composeResources/files/aboutlibraries.json").readText())
            .build()

        val backport = page.libraries.filter { it.uniqueId == "org.threeten:threetenbp" }

        assertEquals(
            listOf(File("third_party/threetenbp/threetenbp_license.txt").readText()),
            backport.flatMap { it.licenses }.map { it.licenseContent },
        )
    }
}
