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
package com.thomaskuenneth.clip4moni

import java.awt.Toolkit
import java.util.ResourceBundle

data class SystemInfo(
    val appVersion: String,
    val appBuildVersion: String,
    val javaVersion: String,
    val javaVendor: String,
    val operatingSystem: String,
    val screenResolution: String,
)

fun systemInfo(): SystemInfo {
    val toolkit = Toolkit.getDefaultToolkit()
    val screen = toolkit.screenSize
    val versionBundle = ResourceBundle.getBundle("version")
    return SystemInfo(
        appVersion = versionBundle.getString("VERSION"),
        appBuildVersion = versionBundle.getString("BUILD_VERSION"),
        javaVersion = System.getProperty("java.version"),
        javaVendor = System.getProperty("java.vendor"),
        operatingSystem = "${System.getProperty("os.name")} ${System.getProperty("os.version")}",
        screenResolution = "${screen.width} \u00d7 ${screen.height} Pixel, ${toolkit.screenResolution} dpi",
    )
}
