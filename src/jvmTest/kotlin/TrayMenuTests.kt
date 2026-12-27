/*
 * TrayMenuTests.kt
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

import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCompositionContext
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.setContent
import com.thomaskuenneth.clip4moni.generated.resources.Res
import com.thomaskuenneth.clip4moni.generated.resources.tray_icon
import de.infix.testBalloon.framework.core.TestCompartment
import de.infix.testBalloon.framework.core.TestConfig
import de.infix.testBalloon.framework.core.disable
import de.infix.testBalloon.framework.core.testSuite
import java.awt.GraphicsEnvironment
import java.awt.Menu
import java.awt.MenuItem
import java.awt.PopupMenu
import java.awt.event.ActionEvent
import java.awt.image.BufferedImage
import javax.swing.SwingUtilities
import kotlin.math.abs
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.jetbrains.compose.resources.painterResource

private const val SEPARATOR = "-"
private const val QUIT = "quit"
private const val ICON_SIZE = 100
private const val MENU_BAR_SIZE = 22
private val first = Snippet("First", "1")
private val second = Snippet("Second", "2")
private val plugins = PluginManager.getPlugins()
private val pluginLabels = plugins.take(PluginManager.SEPARATOR_POSITION) + SEPARATOR + plugins.drop(PluginManager.SEPARATOR_POSITION)
private val fixedLabels = listOf(
    Messages.MI_CLIPBOARD, SEPARATOR,
    Messages.MI_GETFROMCLIPBOARD, Messages.MI_EDITLIST, SEPARATOR,
    Messages.MI_INFO, Messages.MI_SETTINGS, SEPARATOR,
    Messages.MI_QUIT,
)
private val launchItems = listOf(
    LaunchItem.Command("Browser", listOf("open", "-a", "Safari")),
    LaunchItem.Separator,
    LaunchItem.SubMenu("More", listOf(LaunchItem.Command("Editor", listOf("edit")))),
)

val TrayMenuTests by testSuite(
    compartment = { TestCompartment.RealTime },
    testConfig = if (GraphicsEnvironment.isHeadless()) TestConfig.disable() else TestConfig,
) {
    test("the menu without snippets and launch list has no gaps") {
        withMenu(TrayUiState(emptyList(), emptyList())) { menu, _, _ ->
            assertEquals(fixedLabels, menu.labels())
            assertEquals(pluginLabels, menu.submenu(Messages.MI_CLIPBOARD).labels())
        }
    }

    test("snippets come first and the launch list follows the settings") {
        withMenu(TrayUiState(listOf(first, second), launchItems)) { menu, _, _ ->
            val settings = fixedLabels.indexOf(Messages.MI_SETTINGS) + 1
            assertEquals(
                listOf(first.title, second.title, SEPARATOR) +
                    fixedLabels.take(settings) + Messages.MI_LAUNCH + fixedLabels.drop(settings),
                menu.labels(),
            )
            val launch = menu.submenu(Messages.MI_LAUNCH)
            assertEquals(listOf("Browser", SEPARATOR, "More"), launch.labels())
            assertEquals(listOf("Editor"), launch.submenu("More").labels())
        }
    }

    test("every entry does what it says") {
        withMenu(TrayUiState(listOf(first, second), launchItems)) { menu, done, _ ->
            menu.leaves().forEach(MenuItem::choose)

            assertEquals(
                listOf(first.toString(), second.toString()) + plugins +
                    listOf(
                        Messages.MI_GETFROMCLIPBOARD, Messages.MI_EDITLIST, Messages.MI_INFO, Messages.MI_SETTINGS,
                        "[open, -a, Safari]", "[edit]", QUIT,
                    ),
                done,
            )
        }
    }

    test("the menu follows added, renamed, moved and removed snippets") {
        withMenu(TrayUiState(listOf(first), emptyList())) { menu, done, show ->
            val renamed = first.copy(title = "Renamed")
            for (snippets in listOf(listOf(first, second), listOf(second, renamed), listOf(renamed), listOf(second))) {
                show(TrayUiState(snippets, emptyList()))

                assertEquals(snippets.map(Snippet::title) + SEPARATOR + fixedLabels, menu.labels())
                done.clear()
                snippets.indices.forEach { menu.getItem(it).choose() }
                assertEquals(snippets.map(Snippet::toString), done)
            }
            show(TrayUiState(emptyList(), emptyList()))
            assertEquals(fixedLabels, menu.labels())
        }
    }

    test("while a dialog is open only quitting is possible") {
        withMenu(TrayUiState(listOf(first), launchItems)) { menu, _, show ->
            val all = menu.labels().filter { it != SEPARATOR }
            assertEquals(all, menu.enabledLabels())

            show(TrayUiState(listOf(first), launchItems, isDialogOpen = true))
            assertEquals(listOf(Messages.MI_QUIT), menu.enabledLabels())

            show(TrayUiState(listOf(first), launchItems))
            assertEquals(all, menu.enabledLabels())
        }
    }
}

val TrayIconTests by testSuite {
    test("the tray icon shows the whole clipboard, as high as the menu bar and centred") {
        withTrayIcon { painter ->
            val icon = painter.render(ICON_SIZE)

            val columns = icon.filledColumns()
            val rows = icon.filledRows()
            assertEquals(ICON_SIZE, rows.count())
            assertTrue(columns.count() < rows.count())
            assertTrue(abs(columns.first - (ICON_SIZE - 1 - columns.last)) <= 1)
            assertEquals(Color.White.toArgb(), icon.getRGB(ICON_SIZE / 2, ICON_SIZE * 2 / 5))
        }
    }

    test("the metal clip stays light grey at the size of the menu bar") {
        withTrayIcon { painter ->
            val clip = Color(painter.render(MENU_BAR_SIZE).getRGB(MENU_BAR_SIZE / 2, 1))

            assertTrue(clip.luminance() > Color.Gray.luminance(), "$clip")
        }
    }
}

@OptIn(ExperimentalTestApi::class)
private fun withTrayIcon(block: (Painter) -> Unit) = runComposeUiTest {
    lateinit var painter: Painter
    setContent { painter = painterResource(Res.drawable.tray_icon) }
    waitForIdle()
    block(painter)
}

private fun Painter.render(size: Int): BufferedImage {
    val image = toAwtImage(Density(1f), LayoutDirection.Ltr, Size(size.toFloat(), size.toFloat()))
    return BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB).apply {
        createGraphics().run {
            drawImage(image, 0, 0, null)
            dispose()
        }
    }
}

private fun BufferedImage.isFilled(x: Int, y: Int) = getRGB(x, y) ushr 24 != 0

private fun BufferedImage.filledColumns() =
    (0 until width).filter { x -> (0 until height).any { y -> isFilled(x, y) } }.let { it.first()..it.last() }

private fun BufferedImage.filledRows() =
    (0 until height).filter { y -> (0 until width).any { x -> isFilled(x, y) } }.let { it.first()..it.last() }

@OptIn(ExperimentalTestApi::class)
private fun withMenu(
    initial: TrayUiState,
    block: (menu: Menu, done: MutableList<String>, show: (TrayUiState) -> Unit) -> Unit,
) = runComposeUiTest {
    val menu = PopupMenu()
    val done = mutableListOf<String>()
    var uiState by mutableStateOf(initial)
    setContent {
        val context = rememberCompositionContext()
        DisposableEffect(Unit) {
            val composition = menu.setContent(context) {
                TrayMenu(uiState = uiState, actions = RecordingActions(done), onQuit = { done += QUIT })
            }
            onDispose { composition.dispose() }
        }
    }
    waitForIdle()
    block(menu, done) {
        uiState = it
        waitForIdle()
    }
}

private class RecordingActions(private val done: MutableList<String>) : TrayActions {
    override fun copySnippet(snippet: Snippet) { done += snippet.toString() }
    override fun runPlugin(name: String) { done += name }
    override fun launch(arguments: List<String>) { done += arguments.toString() }
    override fun addFromClipboard() { done += Messages.MI_GETFROMCLIPBOARD }
    override fun editList() { done += Messages.MI_EDITLIST }
    override fun showInfo() { done += Messages.MI_INFO }
    override fun showSettings() { done += Messages.MI_SETTINGS }
}

private fun Menu.items() = (0 until itemCount).map(::getItem)
private fun Menu.labels() = items().map(MenuItem::getLabel)
private fun Menu.enabledLabels() = items().filter { it.isEnabled && it.label != SEPARATOR }.map(MenuItem::getLabel)
private fun Menu.submenu(label: String) = items().filterIsInstance<Menu>().single { it.label == label }
private fun Menu.leaves(): List<MenuItem> = items().flatMap { if (it is Menu) it.leaves() else listOf(it) }

private fun MenuItem.choose() = SwingUtilities.invokeAndWait {
    actionListeners.forEach { it.actionPerformed(ActionEvent(this, ActionEvent.ACTION_PERFORMED, actionCommand)) }
}
