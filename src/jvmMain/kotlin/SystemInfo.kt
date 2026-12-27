/*
 * SystemInfo.kt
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

import java.awt.Toolkit
import java.util.ResourceBundle

data class SystemInfo(
    val appVersion: String,
    val javaVersion: String,
    val javaVendor: String,
    val operatingSystem: String,
    val screenResolution: String,
)

fun systemInfo(): SystemInfo {
    val toolkit = Toolkit.getDefaultToolkit()
    val screen = toolkit.screenSize
    return SystemInfo(
        appVersion = ResourceBundle.getBundle("version").getString("VERSION"),
        javaVersion = System.getProperty("java.version"),
        javaVendor = System.getProperty("java.vendor"),
        operatingSystem = "${System.getProperty("os.name")} ${System.getProperty("os.version")}",
        screenResolution = "${screen.width} \u00d7 ${screen.height} Pixel, ${toolkit.screenResolution} dpi",
    )
}
