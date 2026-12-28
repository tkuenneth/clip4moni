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
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.thomaskuenneth.clip4moni.SystemInfo
import com.thomaskuenneth.clip4moni.generated.resources.Res
import com.thomaskuenneth.clip4moni.generated.resources.about_copyright
import com.thomaskuenneth.clip4moni.generated.resources.about_icons
import com.thomaskuenneth.clip4moni.generated.resources.about_license
import com.thomaskuenneth.clip4moni.generated.resources.about_license_name
import com.thomaskuenneth.clip4moni.generated.resources.about_system
import com.thomaskuenneth.clip4moni.generated.resources.about_version
import com.thomaskuenneth.clip4moni.generated.resources.app_name
import com.thomaskuenneth.clip4moni.generated.resources.close
import com.thomaskuenneth.clip4moni.generated.resources.email
import com.thomaskuenneth.clip4moni.generated.resources.open_source_licenses
import com.thomaskuenneth.clip4moni.generated.resources.source_code
import com.thomaskuenneth.clip4moni.generated.resources.tray_icon
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

const val SOURCE_CODE_URL = "https://github.com/tkuenneth/clip4moni"
const val MAIL_ADDRESS = "mail@tkuenneth.dev"
const val LICENSE_URL = "https://www.apache.org/licenses/LICENSE-2.0"

@Composable
fun AboutDialog(uiState: AboutUiState, onShowLicenses: () -> Unit, onClose: () -> Unit) {
    val systemInfo = uiState.systemInfo
    val scrollState = rememberScrollState()
    DialogLayout(buttons = { DismissButton(Res.string.close, onClick = onClose) }) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp).verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Image(
                    painter = painterResource(Res.drawable.tray_icon),
                    contentDescription = null,
                    modifier = Modifier.size(72.dp),
                )
                Text(text = stringResource(Res.string.app_name), style = MaterialTheme.typography.headlineSmall)
                SecondaryText(
                    text = AnnotatedString(stringResource(Res.string.about_version, systemInfo.appVersion)),
                    style = MaterialTheme.typography.bodyMedium,
                )
                SecondaryText(AnnotatedString(stringResource(Res.string.about_copyright)))
                val license = stringResource(Res.string.about_license_name)
                SecondaryText(linkTo(stringResource(Res.string.about_license, license), license, LICENSE_URL))
                SecondaryText(AnnotatedString(stringResource(Res.string.about_icons)))
                FilledTonalButton(onClick = onShowLicenses, shapes = ButtonDefaults.shapes()) {
                    Text(stringResource(Res.string.open_source_licenses))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LinkButton(Res.string.source_code, SOURCE_CODE_URL)
                    LinkButton(Res.string.email, "mailto:$MAIL_ADDRESS")
                }
                SecondaryText(
                    AnnotatedString(
                        stringResource(
                            Res.string.about_system,
                            systemInfo.javaVersion,
                            systemInfo.javaVendor,
                            systemInfo.operatingSystem,
                            systemInfo.screenResolution,
                        )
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
private fun SecondaryText(text: AnnotatedString, style: TextStyle = MaterialTheme.typography.bodySmall) {
    Text(text = text, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, style = style)
}

@Composable
private fun LinkButton(label: StringResource, url: String) {
    val uriHandler = LocalUriHandler.current
    TextButton(onClick = { uriHandler.openUri(url) }, shapes = ButtonDefaults.shapes()) {
        Text(stringResource(label))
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
