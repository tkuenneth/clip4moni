/*
 * AboutDialog.kt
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

import androidx.compose.foundation.Image
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.thomaskuenneth.clip4moni.SystemInfo
import com.thomaskuenneth.clip4moni.generated.resources.Res
import com.thomaskuenneth.clip4moni.generated.resources.about_author
import com.thomaskuenneth.clip4moni.generated.resources.about_license
import com.thomaskuenneth.clip4moni.generated.resources.about_license_name
import com.thomaskuenneth.clip4moni.generated.resources.about_system
import com.thomaskuenneth.clip4moni.generated.resources.about_title
import com.thomaskuenneth.clip4moni.generated.resources.about_warranty
import com.thomaskuenneth.clip4moni.generated.resources.close
import com.thomaskuenneth.clip4moni.generated.resources.open_source_licenses
import com.thomaskuenneth.clip4moni.generated.resources.tray_icon
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

const val SOURCE_CODE_URL = "https://github.com/tkuenneth/clip4moni"
const val MAIL_ADDRESS = "mail@tkuenneth.dev"
const val LICENSE_URL = "https://www.gnu.org/licenses/old-licenses/gpl-2.0-standalone.html"

@Composable
fun AboutDialog(uiState: AboutUiState, onShowLicenses: () -> Unit, onClose: () -> Unit) {
    val systemInfo = uiState.systemInfo
    DialogLayout(
        buttons = {
            TextButton(onClick = onShowLicenses, shapes = ButtonDefaults.shapes()) {
                Text(stringResource(Res.string.open_source_licenses))
            }
            DismissButton(Res.string.close, onClick = onClose)
        },
    ) {
        val scrollState = rememberScrollState()
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(end = 16.dp).verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Image(
                        painter = painterResource(Res.drawable.tray_icon),
                        contentDescription = null,
                        modifier = Modifier.size(72.dp),
                    )
                    Column {
                        Text(
                            text = stringResource(Res.string.about_title, systemInfo.appVersion),
                            style = MaterialTheme.typography.headlineSmall,
                        )
                        Text(stringResource(Res.string.about_author))
                    }
                }
                Text(
                    stringResource(
                        Res.string.about_system,
                        systemInfo.javaVersion,
                        systemInfo.javaVendor,
                        systemInfo.operatingSystem,
                        systemInfo.screenResolution,
                    )
                )
                Column {
                    Text(linkTo(SOURCE_CODE_URL, SOURCE_CODE_URL, SOURCE_CODE_URL))
                    Text(linkTo(MAIL_ADDRESS, MAIL_ADDRESS, "mailto:$MAIL_ADDRESS"))
                }
                Text(stringResource(Res.string.about_license))
                Text(
                    linkTo(
                        text = stringResource(Res.string.about_warranty),
                        link = stringResource(Res.string.about_license_name),
                        url = LICENSE_URL,
                    )
                )
            }
            VerticalScrollbar(
                adapter = rememberScrollbarAdapter(scrollState),
                modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
            )
        }
    }
}

@Composable
private fun linkTo(text: String, link: String, url: String): AnnotatedString {
    val styles = TextLinkStyles(
        style = SpanStyle(color = MaterialTheme.colorScheme.primary, textDecoration = TextDecoration.Underline),
    )
    return buildAnnotatedString {
        append(text.substringBefore(link))
        withLink(LinkAnnotation.Url(url, styles)) { append(link) }
        append(text.substringAfter(link))
    }
}

@Preview(widthDp = 560, heightDp = 480)
@Composable
internal fun AboutPreview() = Clip4MoniTheme(isDark = false) {
    AboutDialog(
        uiState = AboutUiState(
            SystemInfo(
                appVersion = "1.6.0",
                javaVersion = "21.0.9",
                javaVendor = "Amazon.com Inc.",
                operatingSystem = "Mac OS X 27.0",
                screenResolution = "1920 × 1080 Pixel, 72 dpi",
            )
        ),
        onShowLicenses = {},
        onClose = {},
    )
}
