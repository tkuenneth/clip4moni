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

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.awt.ComposeDialog
import androidx.compose.ui.window.launchApplication
import com.thomaskuenneth.clip4moni.AppDialog
import com.thomaskuenneth.clip4moni.PluginManager
import com.thomaskuenneth.clip4moni.Snippet
import com.thomaskuenneth.clip4moni.TrayViewModel
import com.thomaskuenneth.clip4moni.appModule
import com.thomaskuenneth.clip4moni.data.InMemoryPreferences
import com.thomaskuenneth.clip4moni.data.MailApp
import com.thomaskuenneth.clip4moni.data.SettingsRepository
import com.thomaskuenneth.clip4moni.data.SnippetRepository
import com.thomaskuenneth.clip4moni.generated.resources.Res
import com.thomaskuenneth.clip4moni.generated.resources.about
import com.thomaskuenneth.clip4moni.generated.resources.close
import com.thomaskuenneth.clip4moni.generated.resources.edit
import com.thomaskuenneth.clip4moni.generated.resources.edit_entries
import com.thomaskuenneth.clip4moni.generated.resources.edit_entry
import com.thomaskuenneth.clip4moni.generated.resources.email
import com.thomaskuenneth.clip4moni.generated.resources.new_entry
import com.thomaskuenneth.clip4moni.generated.resources.open_source_licenses
import com.thomaskuenneth.clip4moni.generated.resources.replace
import com.thomaskuenneth.clip4moni.generated.resources.settings
import com.thomaskuenneth.clip4moni.generated.resources.show_contents
import de.infix.testBalloon.framework.core.TestCompartment
import de.infix.testBalloon.framework.core.TestConfig
import de.infix.testBalloon.framework.core.disable
import de.infix.testBalloon.framework.core.testSuite
import java.awt.Component
import java.awt.GraphicsEnvironment
import java.awt.Window
import java.awt.event.InputEvent
import java.awt.event.KeyEvent
import java.awt.event.MouseEvent
import java.io.File
import java.net.URI
import java.nio.file.Files
import java.util.Properties
import java.util.concurrent.CopyOnWriteArrayList
import java.util.prefs.Preferences
import javax.accessibility.AccessibleContext
import javax.accessibility.AccessibleText
import javax.swing.SwingUtilities
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.jetbrains.compose.resources.getString
import org.koin.compose.KoinIsolatedContext
import org.koin.core.Koin
import org.koin.dsl.koinApplication
import org.koin.dsl.module

val AppDialogsTests by testSuite(
    compartment = { TestCompartment.RealTime },
    testConfig = if (GraphicsEnvironment.isHeadless()) TestConfig.disable() else TestConfig,
) {
    test("every dialog opens in a window of its own with a fixed size and Esc closes it") {
        val dialogs = listOf(
            AppDialog.SnippetList to Res.string.edit_entries,
            AppDialog.NewEntry("text") to Res.string.new_entry,
            AppDialog.ShowContents("text") to Res.string.show_contents,
            AppDialog.Replace("text") to Res.string.replace,
            AppDialog.Settings to Res.string.settings,
            AppDialog.About to Res.string.about,
        ).map { (dialog, title) -> dialog to getString(title) }
        windowTest {
            for ((opened, title) in dialogs) {
                dialog = opened
                awaitWindows(title)

                window(title).press(KeyEvent.VK_ESCAPE)

                awaitWindows()
                assertNull(dialog)
            }
        }
    }

    test("an entry is edited in a window above the list, with its stored contents") {
        val list = getString(Res.string.edit_entries)
        val entry = getString(Res.string.edit_entry)
        val edit = getString(Res.string.edit)
        windowTest {
            snippets.save(Snippet("Title", "1"), "stored contents")
            dialog = AppDialog.SnippetList
            awaitWindows(list)

            window(list).click(edit)
            awaitWindows(list, entry)
            waitUntil { "stored contents" in window(entry).texts() }

            window(entry).press(KeyEvent.VK_ESCAPE)
            awaitWindows(list)
        }
    }

    test("the plugins with a dialog open it above the entry, and its button closes only that one") {
        val titles = listOf(Res.string.new_entry, Res.string.show_contents, Res.string.replace).map { getString(it) }
        val close = getString(Res.string.close)
        windowTest {
            dialog = AppDialog.NewEntry("text")
            awaitWindows(titles[0])

            window(titles[0]).choosePlugin(PluginManager.MI_SHOW_CONTENTS)
            awaitWindows(titles[0], titles[1])
            waitUntil { "text" in window(titles[1]).texts() }
            window(titles[1]).click(close)
            awaitWindows(titles[0])

            window(titles[0]).choosePlugin(PluginManager.MI_REPLACE)
            awaitWindows(titles[0], titles[2])
            window(titles[2]).click(titles[2])
            awaitWindows(titles[0])
        }
    }

    test("About opens with the height its content needs and the version the app is packaged with") {
        val about = getString(Res.string.about)
        val packaged = File("src/jvmMain/resources/version.properties").reader().use { Properties().apply { load(it) } }
        val version = "${packaged.getProperty("VERSION")} (${packaged.getProperty("BUILD_VERSION")})"
        windowTest {
            dialog = AppDialog.About
            awaitWindows(about)

            waitUntil { version in window(about).texts() }
            assertEquals(AboutHeight.value.toInt(), window(about).height)
        }
    }

    test("the licenses open above About") {
        val about = getString(Res.string.about)
        val licenses = getString(Res.string.open_source_licenses)
        windowTest {
            dialog = AppDialog.About
            awaitWindows(about)

            window(about).click(licenses)
            awaitWindows(about, licenses)

            window(licenses).press(KeyEvent.VK_ESCAPE)
            awaitWindows(about)
        }
    }

    test("the e-mail button of About opens the mail app") {
        val about = getString(Res.string.about)
        val email = getString(Res.string.email)
        windowTest {
            dialog = AppDialog.About
            awaitWindows(about)

            window(about).click(email)

            waitUntil { mails.isNotEmpty() }
            assertEquals(listOf(URI("mailto:$MAIL_ADDRESS")), mails)
        }
    }

    test("the tray menu starts with the snippets of the stored folder") {
        windowTest {
            snippets.save(Snippet("Title", "1"), "text")

            assertEquals(listOf(Snippet("Title", "1")), koin.get<TrayViewModel>().uiState.value.snippets)
        }
    }
}

private val TIMEOUT = 10.seconds
private val INTERVAL = 50.milliseconds

private class WindowTest(val koin: Koin, val mails: List<URI>) {
    var dialog by mutableStateOf<AppDialog?>(null)
    val snippets: SnippetRepository = koin.get()

    suspend fun waitUntil(condition: () -> Boolean) = withTimeout(TIMEOUT) {
        while (!condition()) delay(INTERVAL)
    }

    suspend fun awaitWindows(vararg titles: String) {
        waitUntil { openWindows().map(ComposeDialog::getTitle).toSet() == titles.toSet() }
        assertEquals(emptyList(), openWindows().filter { it.isResizable }.map(ComposeDialog::getTitle), "resizable")
    }

    fun window(title: String) = openWindows().single { it.title == title }

    suspend fun ComposeDialog.click(label: String) {
        waitUntil { button(label) != null }
        SwingUtilities.invokeAndWait { button(label)?.accessibleAction?.doAccessibleAction(0) }
    }

    suspend fun ComposeDialog.choosePlugin(name: String) {
        rightClick()
        click(name)
    }
}

private fun windowTest(block: suspend WindowTest.() -> Unit) = runBlocking {
    val directory = Files.createTempDirectory("clip4moni").toFile()
    val mails = CopyOnWriteArrayList<URI>()
    val replacements = module {
        single<Preferences> { InMemoryPreferences() }
        single<MailApp> { MailApp { mails += it } }
    }
    val koinApplication = koinApplication { modules(appModule, replacements) }
    val koin = koinApplication.koin
    val settings = koin.get<SettingsRepository>()
    settings.save(settings.settings.value.copy(snippetsDirectory = directory.path))
    val windowTest = WindowTest(koin, mails)
    val application = launchApplication {
        LaunchedEffect(Unit) { awaitCancellation() }
        KoinIsolatedContext(koinApplication) {
            AppDialogs(dialog = windowTest.dialog, onReplaced = {}, onClose = { windowTest.dialog = null })
        }
    }
    try {
        windowTest.block()
    } finally {
        application.cancelAndJoin()
        koinApplication.close()
        directory.deleteRecursively()
    }
}

private fun openWindows() = Window.getWindows().filterIsInstance<ComposeDialog>().filter { it.isShowing }

private fun ComposeDialog.target(): Component = mostRecentFocusOwner ?: this

private fun ComposeDialog.press(keyCode: Int) = SwingUtilities.invokeLater {
    val target = target()
    target.dispatchEvent(
        KeyEvent(target, KeyEvent.KEY_PRESSED, System.currentTimeMillis(), 0, keyCode, KeyEvent.CHAR_UNDEFINED)
    )
}

private fun ComposeDialog.rightClick() = SwingUtilities.invokeLater {
    val target = SwingUtilities.getDeepestComponentAt(contentPane, contentPane.width / 2, contentPane.height / 2)
    for (id in listOf(MouseEvent.MOUSE_MOVED, MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED)) {
        val pressed = id == MouseEvent.MOUSE_PRESSED
        target.dispatchEvent(
            MouseEvent(
                target, id, System.currentTimeMillis(), if (pressed) InputEvent.BUTTON3_DOWN_MASK else 0,
                target.width / 2, target.height / 2, 1, pressed,
                if (id == MouseEvent.MOUSE_MOVED) MouseEvent.NOBUTTON else MouseEvent.BUTTON3,
            )
        )
    }
}

private fun ComposeDialog.accessibles(): List<AccessibleContext> {
    val found = mutableListOf<AccessibleContext>()
    fun collect(context: AccessibleContext) {
        found += context
        for (index in 0 until context.accessibleChildrenCount) {
            context.getAccessibleChild(index)?.accessibleContext?.let(::collect)
        }
    }
    if (SwingUtilities.isEventDispatchThread()) {
        collect(accessibleContext)
    } else {
        SwingUtilities.invokeAndWait { collect(accessibleContext) }
    }
    return found
}

private fun ComposeDialog.button(label: String) =
    accessibles().firstOrNull { it.accessibleName == label && it.accessibleAction != null }

private fun ComposeDialog.texts(): List<String> = accessibles().flatMap { context ->
    val text = context.accessibleText
    listOfNotNull(
        context.accessibleName,
        text?.let { (0 until it.charCount).joinToString("") { index -> it.getAtIndex(AccessibleText.CHARACTER, index).orEmpty() } },
    )
}
