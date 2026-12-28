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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performCustomAccessibilityActionWithLabel
import androidx.compose.ui.test.performFirstLinkClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.rightClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.waitUntilAtLeastOneExists
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import com.thomaskuenneth.clip4moni.Messages
import com.thomaskuenneth.clip4moni.Snippet
import com.thomaskuenneth.clip4moni.SystemInfo
import com.thomaskuenneth.clip4moni.data.Settings
import com.thomaskuenneth.clip4moni.data.SnippetRepository
import com.thomaskuenneth.clip4moni.generated.resources.Res
import com.thomaskuenneth.clip4moni.generated.resources.about_license
import com.thomaskuenneth.clip4moni.generated.resources.about_license_name
import com.thomaskuenneth.clip4moni.generated.resources.bring_to_front
import com.thomaskuenneth.clip4moni.generated.resources.cancel
import com.thomaskuenneth.clip4moni.generated.resources.choose
import com.thomaskuenneth.clip4moni.generated.resources.close
import com.thomaskuenneth.clip4moni.generated.resources.contents
import com.thomaskuenneth.clip4moni.generated.resources.copy
import com.thomaskuenneth.clip4moni.generated.resources.decode
import com.thomaskuenneth.clip4moni.generated.resources.delete
import com.thomaskuenneth.clip4moni.generated.resources.description
import com.thomaskuenneth.clip4moni.generated.resources.edit
import com.thomaskuenneth.clip4moni.generated.resources.email
import com.thomaskuenneth.clip4moni.generated.resources.invalid_expression
import com.thomaskuenneth.clip4moni.generated.resources.invalid_replacement
import com.thomaskuenneth.clip4moni.generated.resources.move_down
import com.thomaskuenneth.clip4moni.generated.resources.move_up
import com.thomaskuenneth.clip4moni.generated.resources.open_source_licenses
import com.thomaskuenneth.clip4moni.generated.resources.repair
import com.thomaskuenneth.clip4moni.generated.resources.replace
import com.thomaskuenneth.clip4moni.generated.resources.replace_from
import com.thomaskuenneth.clip4moni.generated.resources.replace_to
import com.thomaskuenneth.clip4moni.generated.resources.save
import com.thomaskuenneth.clip4moni.generated.resources.save_failed
import com.thomaskuenneth.clip4moni.generated.resources.snippets_directory
import com.thomaskuenneth.clip4moni.generated.resources.source_code
import de.infix.testBalloon.framework.core.TestCompartment
import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.awaitCancellation
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString

private val first = Snippet("First", "1")
private val second = Snippet("Second", "2")
private val third = Snippet("Third", "3")

@OptIn(ExperimentalTestApi::class)
val DialogTests by testSuite(compartment = { TestCompartment.RealTime }) {
    test("a click selects a snippet") {
        runComposeUiTest {
            show { SnippetListDialog(listViewModel(), onClose = {}) }
            onNodeWithText(first.title).assertIsSelected()

            onNodeWithText(second.title).performClick()

            onNodeWithText(second.title).assertIsSelected()
        }
    }

    test("dragging a snippet by its handle moves it, and the order is saved when it is dropped") {
        val repository = FakeSnippetRepository(first to "a", second to "b", third to "c")
        runComposeUiTest {
            show { SnippetListDialog(SnippetListViewModel(repository, FakeClipboardRepository()), onClose = {}) }

            grab(first)
            dragBy(rows = 2)
            assertEquals(listOf(second, third, first), displayed(first, second, third))
            assertEquals(0, repository.moves)
            onNodeWithText(first.title).assertIsSelected()
            drop()
            waitUntil { repository.snippets.value == listOf(second, third, first) }
            onNodeWithText(first.title).assertIsSelected()

            grab(first)
            dragBy(rows = -1)
            drop()
            waitUntil { repository.snippets.value == listOf(second, first, third) }
            assertEquals(listOf(second, first, third), displayed(first, second, third))
            assertEquals(2, repository.moves)
        }
    }

    test("the keyboard goes from snippet to snippet and skips the handles") {
        runComposeUiTest(config = ComposeUiTestConfig(inputMode = InputMode.Keyboard)) {
            show { SnippetListDialog(listViewModel(), onClose = {}) }
            onNodeWithText(first.title).requestFocus()

            onNodeWithText(first.title).performKeyInput { pressKey(Key.Tab) }

            onNodeWithText(second.title).assertIsFocused()
        }
    }

    test("a renamed snippet can still be dragged") {
        val repository = FakeSnippetRepository(first to "a", second to "b")
        runComposeUiTest {
            show { SnippetListDialog(SnippetListViewModel(repository, FakeClipboardRepository()), onClose = {}) }
            val renamed = second.copy(title = "Renamed")
            repository.snippets.value = listOf(first, renamed)
            waitUntil { onAllNodesWithText(renamed.title).fetchSemanticsNodes().isNotEmpty() }

            grab(renamed)
            dragBy(rows = -1)
            drop()

            waitUntil { repository.snippets.value == listOf(renamed, first) }
        }
    }

    test("a snippet flung and dropped at once is saved where it is shown") {
        val repository = FakeSnippetRepository(first to "a", second to "b", third to "c")
        runComposeUiTest {
            show { SnippetListDialog(SnippetListViewModel(repository, FakeClipboardRepository()), onClose = {}) }
            val rowHeight = onNodeWithText(first.title).fetchSemanticsNode().size.height.toFloat()

            grab(first)
            onRoot().performMouseInput {
                repeat(FLING_STEPS) { moveBy(Offset(0f, rowHeight * 2 / FLING_STEPS)) }
                release()
            }
            waitUntil { repository.snippets.value != listOf(first, second, third) }
            waitForIdle()

            assertEquals(displayed(first, second, third), repository.snippets.value)
        }
    }

    test("the other snippets glide to their new places") {
        runComposeUiTest {
            show { SnippetListDialog(listViewModel(), onClose = {}) }
            val start = topOf(second)
            val end = topOf(first)
            grab(first)
            mainClock.autoAdvance = false

            dragBy(rows = 1)
            val tops = List(FRAMES) {
                mainClock.advanceTimeByFrame()
                topOf(second)
            }

            assertTrue(tops.any { it > end && it < start }, "$start to $end: $tops")
            mainClock.autoAdvance = true
            waitForIdle()
            assertEquals(end, topOf(second))
        }
    }

    test("a dragged snippet has the colour Material gives it") {
        var dragged = Color.Unspecified
        runComposeUiTest {
            show {
                dragged = MaterialTheme.colorScheme.tertiaryContainer
                SnippetListDialog(listViewModel(), onClose = {})
            }
            fun colors() = onNodeWithText(first.title).captureToImage().toPixelMap().buffer.toSet()
            assertFalse(dragged.toArgb() in colors())

            grab(first)
            dragBy(rows = 1)

            assertTrue(dragged.toArgb() in colors())
        }
    }

    test("a screen reader can move a snippet as far as the list allows") {
        val texts = texts(Res.string.move_up, Res.string.move_down)
        val repository = FakeSnippetRepository(first to "a", second to "b", third to "c")
        runComposeUiTest {
            show { SnippetListDialog(SnippetListViewModel(repository, FakeClipboardRepository()), onClose = {}) }
            assertEquals(listOf(texts[1]), moveActions(first).map { it.label })
            assertEquals(texts, moveActions(second).map { it.label })
            assertEquals(listOf(texts[0]), moveActions(third).map { it.label })

            onNodeWithText(first.title).performCustomAccessibilityActionWithLabel(texts[1])
            waitUntil { displayed(first, second, third) == listOf(second, first, third) }
            assertEquals(listOf(second, first, third), repository.snippets.value)

            onNodeWithText(first.title).performCustomAccessibilityActionWithLabel(texts[0])
            waitUntil { displayed(first, second, third) == listOf(first, second, third) }
            assertEquals(listOf(first, second, third), repository.snippets.value)
        }
    }

    test("every button of the list acts on the selected snippet") {
        val texts = texts(Res.string.edit, Res.string.copy, Res.string.delete)
        val close = getString(Res.string.close)
        val repository = FakeSnippetRepository(first to "a", second to "b")
        val clipboard = FakeClipboardRepository()
        val done = mutableListOf<String>()
        runComposeUiTest {
            val viewModel = SnippetListViewModel(repository, clipboard)
            show { SnippetListDialog(viewModel, onClose = { done += "closed" }) }

            button(texts[0]).performClick()
            waitForIdle()
            assertEquals(first, viewModel.uiState.value.editedSnippet)
            button(texts[1]).performClick()
            waitForIdle()
            assertEquals("a", clipboard.text)
            button(texts[2]).performClick()
            waitForIdle()
            assertEquals(listOf(second), repository.snippets.value)
            texts.forEach { button(it).assertIsNotEnabled() }
            button(close).performClick()

            assertEquals(listOf("closed"), done)
        }
    }

    test("an entry is edited and saved, and the dialog closes") {
        val texts = texts(Res.string.description, Res.string.contents, Res.string.save)
        val repository = FakeSnippetRepository(first to "a")
        val done = mutableListOf<String>()
        runComposeUiTest {
            val viewModel = EntryViewModel(repository, first)
            show { EntryDialog(viewModel, onClose = { done += "closed" }) }
            field(texts[0]).performTextReplacement("Renamed")
            field(texts[1]).performTextReplacement("changed")

            button(texts[2]).performClick()
            waitForIdle()

            assertEquals(listOf(first.copy(title = "Renamed")), repository.snippets.value)
            assertEquals("changed", repository.contents[first.fileName])
            assertEquals(listOf("closed"), done)
        }
    }

    test("Enter in the description saves the entry") {
        val description = getString(Res.string.description)
        val repository = FakeSnippetRepository(first to "a")
        runComposeUiTest {
            val viewModel = EntryViewModel(repository, first)
            show { EntryDialog(viewModel, onClose = {}) }
            field(description).performTextReplacement("Renamed")

            field(description).performKeyInput { pressKey(Key.Enter) }
            waitForIdle()

            assertEquals(listOf(first.copy(title = "Renamed")), repository.snippets.value)
        }
    }

    test("a new or existing entry can be saved only with a description and contents") {
        val texts = texts(Res.string.description, Res.string.contents, Res.string.save)
        for (snippet in listOf(null, first)) {
            val repository = FakeSnippetRepository(first to "a")
            runComposeUiTest {
                show { EntryDialog(EntryViewModel(repository, snippet, clipboardText = "text"), onClose = {}) }

                for ((description, contents) in listOf("" to "text", "Title" to "", "" to "")) {
                    field(texts[1]).performTextReplacement(contents)
                    field(texts[0]).performTextReplacement(description)
                    button(texts[2]).assertIsNotEnabled()
                    field(texts[0]).performKeyInput { pressKey(Key.Enter) }
                    waitForIdle()
                    assertEquals(listOf(first), repository.snippets.value)
                }

                field(texts[0]).performTextReplacement("Title")
                field(texts[1]).performTextReplacement("text")
                button(texts[2]).assertIsEnabled()
            }
        }
    }

    test("an entry cannot be saved before its contents are loaded") {
        val description = getString(Res.string.description)
        val contents = getString(Res.string.contents)
        val save = getString(Res.string.save)
        val stored = FakeSnippetRepository(first to "a")
        val loading = object : SnippetRepository by stored {
            override suspend fun readContents(snippet: Snippet): String = awaitCancellation()
        }
        runComposeUiTest {
            show { EntryDialog(EntryViewModel(loading, first), onClose = {}) }

            button(save).assertIsNotEnabled()
            onNodeWithText(contents).assertIsNotEnabled()
            field(description).performTextReplacement("Renamed")
            field(description).performKeyInput { pressKey(Key.Enter) }
            waitForIdle()

            assertEquals(listOf(first), stored.snippets.value)
        }
    }

    test("the dialogs are dark or light like the system") {
        runComposeUiTest {
            val surfaces = mutableMapOf<Boolean, Color>()
            setContent {
                for (isDark in listOf(true, false)) {
                    Clip4MoniTheme(isDark = isDark) {
                        val surface = MaterialTheme.colorScheme.surface
                        SideEffect { surfaces[isDark] = surface }
                    }
                }
            }
            waitForIdle()

            assertEquals(
                mapOf(true to darkColorScheme().surface, false to lightColorScheme().surface),
                surfaces.toMap(),
            )
        }
    }

    test("everything fits into the two small dialogs") {
        val texts = texts(
            Res.string.bring_to_front, Res.string.replace_to, Res.string.save,
            Res.string.invalid_replacement, Res.string.replace,
        )
        val settings = SettingsViewModel(
            FakeSettingsRepository(Settings("/snippets", bringToFront = true)),
            FakeSnippetRepository(), FakeDirectoryChooser(null), isMac = true,
        )
        val replace = ReplaceViewModel("Monday").apply {
            expression.setTextAndPlaceCursorAtEnd("Mon")
            replacement.setTextAndPlaceCursorAtEnd("$1")
            replace()
        }
        val dialogs = listOf<Pair<List<String>, @Composable () -> Unit>>(
            listOf(texts[0], texts[2]) to { SettingsDialog(settings, onClose = {}) },
            listOf(texts[1], texts[3], texts[4]) to { ReplaceDialog(replace, onReplaced = {}, onClose = {}) },
        )
        for ((labels, dialog) in dialogs) {
            runComposeUiTest {
                var height by mutableStateOf(SmallHeight * 2)
                show { Box(Modifier.size(DialogWidth, height)) { dialog() } }
                fun bounds() = labels.map { onNodeWithText(it).getUnclippedBoundsInRoot() }
                val unconstrained = bounds().map { it.height }

                height = SmallHeight - TitleBarHeight
                waitForIdle()

                assertEquals(unconstrained, bounds().map { it.height })
                val (lastControl, confirmButton) = bounds().takeLast(2)
                assertTrue(lastControl.bottom <= confirmButton.top)
            }
        }
    }

    test("the open source licenses list the libraries of the app") {
        runComposeUiTest {
            show { LicensesDialog(onClose = {}) }

            waitUntilAtLeastOneExists(hasText("AboutLibraries", substring = true), timeoutMillis = 10_000)
        }
    }

    test("the text of a license is closed with the same button as the list") {
        val close = getString(Res.string.close)
        runComposeUiTest {
            show { LicensesDialog(onClose = {}) }
            waitUntilAtLeastOneExists(hasText("AboutLibraries", substring = true), timeoutMillis = 10_000)
            onAllNodesWithText("AboutLibraries", substring = true).onFirst().performClick()

            onNode(hasText(close) and hasClickAction() and hasAnyAncestor(isDialog())).performClick()

            onNode(isDialog()).assertDoesNotExist()
        }
    }

    test("cancelling an entry closes the dialog and saves nothing") {
        val texts = texts(Res.string.contents, Res.string.cancel)
        val repository = FakeSnippetRepository(first to "a")
        val done = mutableListOf<String>()
        runComposeUiTest {
            val viewModel = EntryViewModel(repository, first)
            show { EntryDialog(viewModel, onClose = { done += "closed" }) }
            field(texts[0]).performTextReplacement("changed")

            button(texts[1]).performClick()

            assertEquals("a", repository.contents[first.fileName])
            assertEquals(listOf("closed"), done)
        }
    }

    test("an entry that cannot be saved keeps the dialog open with a message") {
        val texts = texts(Res.string.save, Res.string.save_failed, Res.string.description)
        val done = mutableListOf<String>()
        runComposeUiTest {
            val viewModel = EntryViewModel(FakeSnippetRepository().apply { canSave = false }, snippet = null, "text")
            show { EntryDialog(viewModel, onClose = { done += "closed" }) }
            field(texts[2]).performTextReplacement("Title")

            button(texts[0]).performClick()

            onNodeWithText(texts[1]).assertIsDisplayed()
            assertEquals(emptyList(), done)
        }
    }

    test("a right-click on the contents offers the plugins") {
        val contents = getString(Res.string.contents)
        runComposeUiTest {
            val viewModel = EntryViewModel(FakeSnippetRepository(), snippet = null, clipboardText = "text")
            show { EntryDialog(viewModel, onClose = {}) }

            field(contents).performMouseInput { rightClick(center) }
            onNodeWithText(Messages.getString("MI_UPPERCASE")).performClick()

            assertEquals("TEXT", viewModel.contents.text.toString())
        }
    }

    test("the settings are chosen, repaired and saved") {
        val texts = texts(Res.string.choose, Res.string.repair, Res.string.bring_to_front, Res.string.save)
        val settings = FakeSettingsRepository(Settings("/snippets", bringToFront = true))
        val snippets = FakeSnippetRepository()
        val done = mutableListOf<String>()
        runComposeUiTest {
            val viewModel = SettingsViewModel(settings, snippets, FakeDirectoryChooser("/other"), isMac = true)
            show { SettingsDialog(viewModel, onClose = { done += "closed" }) }
            button(texts[0]).performClick()
            button(texts[1]).performClick()
            onNode(hasText(texts[2]) and isToggleable()).assertIsOn().performClick().assertIsOff()

            button(texts[3]).performClick()
            waitForIdle()

            assertEquals(1, snippets.repairs)
            assertEquals(Settings("/other", bringToFront = false), settings.settings.value)
            assertEquals(listOf("closed"), done)
        }
    }

    test("the settings can be saved only while the snippets folder is readable") {
        val texts = texts(Res.string.snippets_directory, Res.string.save, Res.string.choose)
        val stored = Settings("/gone", bringToFront = true)
        val settings = FakeSettingsRepository(stored).apply { unreadableDirectories = setOf("/gone", "") }
        runComposeUiTest {
            val viewModel =
                SettingsViewModel(settings, FakeSnippetRepository(), FakeDirectoryChooser("/chosen"), isMac = true)
            show { SettingsDialog(viewModel, onClose = {}) }
            button(texts[1]).assertIsNotEnabled()

            field(texts[0]).performTextReplacement("/snippets")
            button(texts[1]).assertIsEnabled()

            field(texts[0]).performTextReplacement("")
            button(texts[1]).assertIsNotEnabled()
            field(texts[0]).performKeyInput { pressKey(Key.Enter) }
            waitForIdle()
            assertEquals(stored, settings.settings.value)

            button(texts[2]).performClick()
            button(texts[1]).assertIsEnabled()
        }
    }

    test("the setting for the Mac is not shown elsewhere and keeps its value") {
        val texts = texts(Res.string.bring_to_front, Res.string.snippets_directory)
        val settings = FakeSettingsRepository(Settings("/snippets", bringToFront = true))
        runComposeUiTest {
            val viewModel =
                SettingsViewModel(settings, FakeSnippetRepository(), FakeDirectoryChooser(null), isMac = false)
            show { SettingsDialog(viewModel, onClose = {}) }
            onNodeWithText(texts[0]).assertDoesNotExist()
            field(texts[1]).performTextReplacement("/typed")

            field(texts[1]).performKeyInput { pressKey(Key.Enter) }
            waitForIdle()

            assertEquals(Settings("/typed", bringToFront = true), settings.settings.value)
        }
    }

    test("the contents are shown decoded on request") {
        val decode = getString(Res.string.decode)
        runComposeUiTest {
            val viewModel = ShowContentsViewModel("N\\u00fcrnberg")
            show { ShowContentsDialog(viewModel, onClose = {}) }
            onNodeWithText("N\\u00fcrnberg").assertIsDisplayed()

            onNode(hasText(decode) and isToggleable())
                .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Checkbox))
                .performClick()

            onNodeWithText("N\u00fcrnberg").assertIsDisplayed()
        }
    }

    test("replacing names the wrong field and then hands over the new text") {
        val texts = texts(
            Res.string.replace_from, Res.string.replace_to, Res.string.replace,
            Res.string.invalid_expression, Res.string.invalid_replacement,
        )
        val replaced = mutableListOf<String>()
        runComposeUiTest {
            val viewModel = ReplaceViewModel("Monday")
            show { ReplaceDialog(viewModel, onReplaced = replaced::add, onClose = {}) }
            field(texts[0]).performTextReplacement("(")
            button(texts[2]).performClick()
            onNodeWithText(texts[3]).assertIsDisplayed()

            field(texts[0]).performTextReplacement("Mon")
            field(texts[1]).performTextReplacement("$1")
            button(texts[2]).performClick()
            onNodeWithText(texts[4]).assertIsDisplayed()
            onNodeWithText(texts[3]).assertDoesNotExist()

            field(texts[1]).performTextReplacement("Sun")
            field(texts[1]).performKeyInput { pressKey(Key.Enter) }
            assertEquals(listOf("Sunday"), replaced)
        }
    }

    test("the dialogs that only show something are closed with their button") {
        val close = getString(Res.string.close)
        val dialogs = listOf<@Composable (() -> Unit) -> Unit>(
            { onClose -> ShowContentsDialog(ShowContentsViewModel("text"), onClose) },
            { onClose -> AboutDialog(aboutUiState, onShowLicenses = {}, onClose) },
            { onClose -> LicensesDialog(onClose) },
        )
        for (dialog in dialogs) {
            var closed = 0
            runComposeUiTest {
                show { dialog { closed++ } }

                button(close).performClick()

                assertEquals(1, closed)
            }
        }
    }

    test("everything in About is visible without scrolling") {
        runComposeUiTest {
            show {
                Box(Modifier.size(DialogWidth, AboutHeight - TitleBarHeight)) {
                    AboutDialog(aboutUiState, onShowLicenses = {}, onClose = {})
                }
            }

            val content = onNode(hasScrollAction()).fetchSemanticsNode().config

            assertEquals(0f, content[SemanticsProperties.VerticalScrollAxisRange].maxValue())
        }
    }

    test("About shows the version, and its links lead where they say") {
        val license = getString(Res.string.about_license, getString(Res.string.about_license_name))
        val texts = texts(Res.string.open_source_licenses, Res.string.source_code, Res.string.email)
        val opened = mutableListOf<String>()
        runComposeUiTest {
            show(uriHandler = object : UriHandler {
                override fun openUri(uri: String) {
                    opened += uri
                }
            }) {
                AboutDialog(aboutUiState, onShowLicenses = { opened += "licenses" }, onClose = {})
            }
            onNodeWithText("1.2.3 (2026010101)").assertIsDisplayed()
            onNodeWithText("21 (Vendor)", substring = true).assertIsDisplayed()

            onNodeWithText(license).performScrollTo().performFirstLinkClick()
            texts.forEach { button(it).performScrollTo().performClick() }

            assertEquals(listOf(LICENSE_URL, "licenses", SOURCE_CODE_URL, "mailto:$MAIL_ADDRESS"), opened)
        }
    }
}

private val TitleBarHeight = 40.dp
private val aboutUiState =
    AboutUiState(SystemInfo("1.2.3", "2026010101", "21", "Vendor", "macOS", "1 \u00d7 1"))
private const val FRAMES = 10
private const val DRAG_STEPS = 8
private const val FLING_STEPS = 3

private fun listViewModel() =
    SnippetListViewModel(FakeSnippetRepository(first to "a", second to "b"), FakeClipboardRepository())

private suspend fun texts(vararg resources: StringResource) = resources.map { getString(it) }

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.show(uriHandler: UriHandler? = null, content: @Composable () -> Unit) = setContent {
    Clip4MoniTheme(isDark = false) {
        CompositionLocalProvider(
            LocalUriHandler provides (uriHandler ?: LocalUriHandler.current),
            content = content,
        )
    }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.button(label: String) = onNode(hasText(label) and hasClickAction() and !hasSetTextAction())

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.field(label: String) = onNode(hasText(label) and hasSetTextAction())

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.topOf(snippet: Snippet) = onNodeWithText(snippet.title).getUnclippedBoundsInRoot().top

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.displayed(vararg snippets: Snippet) = snippets.sortedBy { topOf(it) }

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.moveActions(snippet: Snippet) =
    onNodeWithText(snippet.title).fetchSemanticsNode().config[SemanticsActions.CustomActions]

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.grab(snippet: Snippet) {
    val row = onNodeWithText(snippet.title).fetchSemanticsNode().boundsInRoot
    val handle = onAllNodesWithTag(DRAG_HANDLE_TAG, useUnmergedTree = true).fetchSemanticsNodes()
        .single { it.boundsInRoot.center.y in row.top..row.bottom }
    onRoot().performMouseInput {
        moveTo(handle.boundsInRoot.center)
        press()
    }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.dragBy(rows: Int) {
    val rowHeight = onNodeWithText(first.title).fetchSemanticsNode().size.height.toFloat()
    onRoot().performMouseInput { repeat(DRAG_STEPS) { moveBy(Offset(0f, rowHeight * rows / DRAG_STEPS)) } }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.drop() {
    onRoot().performMouseInput { release() }
    waitForIdle()
}
