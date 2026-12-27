/*
 * Main.kt
 *
 * This file is part of Clip4Moni.
 *
 * Copyright (C) 2022 - 2026  Thomas Kuenneth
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

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.window.Tray
import androidx.compose.ui.window.application
import androidx.compose.ui.window.isTraySupported
import com.thomaskuenneth.clip4moni.generated.resources.Res
import com.thomaskuenneth.clip4moni.generated.resources.tray_icon
import java.awt.Taskbar
import java.awt.datatransfer.*
import java.io.ByteArrayInputStream
import java.io.File
import java.io.IOException
import java.nio.charset.StandardCharsets
import java.nio.file.FileSystems
import java.nio.file.Paths
import java.nio.file.StandardWatchEventKinds
import java.nio.file.WatchKey
import java.util.ResourceBundle.getBundle
import java.util.logging.Level
import java.util.logging.Logger
import javax.swing.DefaultListModel
import javax.swing.JOptionPane
import javax.swing.SwingUtilities
import kotlin.system.exitProcess
import org.jetbrains.compose.resources.painterResource

private val CLASSNAME = Clip4Moni::class.java.name
private val LOGGER = Logger.getLogger(CLASSNAME)

private lateinit var systemClipboard: Clipboard
private lateinit var plainText: DataFlavor

val instance = Clip4Moni()

fun main() {
    if (!isTraySupported) {
        LOGGER.log(Level.SEVERE, "system tray not supported")
        exitProcess(1)
    }
    SwingUtilities.invokeLater {
        instance.setup()
    }
    application {
        val uiState by instance.viewModel.uiState.collectAsState()
        Tray(
            icon = painterResource(Res.drawable.tray_icon),
            tooltip = Helper.PROGNAME,
            onAction = instance::editList,
        ) {
            TrayMenu(uiState = uiState, actions = instance, onQuit = ::exitApplication)
        }
    }
}

fun paste(filename: String?) {
    FileHelper.createFilename(filename)?.let { file ->
        FileHelper.loadFile(file)?.let { contents ->
            setContents(contents)
        }
    }
}

private fun prepareClipboard() {
    systemClipboard = Helper.getSystemClipboard()
    try {
        plainText = DataFlavor("text/plain")
    } catch (ex: ClassNotFoundException) {
        LOGGER.throwing(CLASSNAME, "prepareClipboard()", ex)
    }
}

private fun setContents(text: String) {
    val t: Transferable = if (text.startsWith("{\\rtf1")) {
        object : Transferable {
            override fun getTransferDataFlavors(): Array<DataFlavor> {
                try {
                    return arrayOf(DataFlavor("text/rtf"))
                } catch (ex: ClassNotFoundException) {
                    LOGGER.log(Level.SEVERE, "setContents()", ex)
                }
                return arrayOf(DataFlavor.getTextPlainUnicodeFlavor())
            }

            override fun isDataFlavorSupported(flavor: DataFlavor): Boolean {
                return true
            }

            override fun getTransferData(flavor: DataFlavor): Any {
                return ByteArrayInputStream(text.toByteArray(StandardCharsets.US_ASCII))
            }
        }
    } else {
        StringSelection(text)
    }
    systemClipboard.setContents(t, instance)
}

private fun copyFromClipboard(): String {
    val sb = StringBuilder()
    try {
        systemClipboard.getContents(null)?.let { contents ->
            for (flavor in contents.transferDataFlavors) {
                if (flavor.isMimeTypeEqual(plainText)) {
                    try {
                        flavor.getReaderForText(contents).use { reader ->
                            var ch: Int
                            while (reader.read().also { ch = it } != -1) {
                                sb.append(ch.toChar())
                            }
                        }
                    } catch (e: Exception) {
                        LOGGER.throwing(CLASSNAME, "copyFromClipboard()", e)
                    }
                    break
                }
            }
        }
    } catch (e: IllegalStateException) {
        LOGGER.throwing(CLASSNAME, "copyFromClipboard()", e)
    }
    return sb.toString()
}

class Clip4Moni : TrayActions, ClipboardOwner {

    val viewModel = TrayViewModel(
        store = FileSnippetStore(Helper::getFileList),
        launchItems = parseLaunchList(FileHelper.loadFile(File(System.getProperty("user.home"), "LaunchList.txt"))),
    )

    private val editorEntries = DefaultListModel<Entry>()

    fun setup() {
        setupTaskbar()
        prepareClipboard()
        setupWatchService()
    }

    private fun setupTaskbar() {
        if (Taskbar.isTaskbarSupported()) {
            Taskbar.getTaskbar().run {
                if (isSupported(Taskbar.Feature.ICON_IMAGE)) {
                    iconImage = UIHelper.getImageIcon(Clip4Moni::class.java, PROGRAM_ICON).image
                }
            }
        }
    }

    private fun setupWatchService() {
        val t = Thread {
            try {
                val watchService = FileSystems.getDefault().newWatchService()
                val path =
                    Paths.get(Helper.getSnippetsDir().absolutePath)
                path.register(
                    watchService,
                    StandardWatchEventKinds.ENTRY_CREATE,
                    StandardWatchEventKinds.ENTRY_DELETE,
                    StandardWatchEventKinds.ENTRY_MODIFY
                )
                var key: WatchKey
                while (watchService.take().also { key = it } != null) {
                    for (event in key.pollEvents()) {
                        val name = event.context().toString()
                        if (Helper.LISTNAME == name) {
                            SwingUtilities.invokeLater {
                                if (viewModel.reload()) {
                                    showInEditor(viewModel.uiState.value.snippets)
                                }
                            }
                        }
                    }
                    key.reset()
                }
            } catch (e: IOException) {
                LOGGER.log(Level.SEVERE, "setupWatchService()", e)
            } catch (e: InterruptedException) {
                LOGGER.log(Level.SEVERE, "setupWatchService()", e)
            }
        }
        t.isDaemon = true
        t.start()
    }

    private fun showInEditor(snippets: List<Snippet>) {
        editorEntries.removeAllElements()
        snippets.forEach { editorEntries.addElement(Entry(it.title, it.fileName)) }
    }

    private fun editorSnippets(): List<Snippet> =
        editorEntries.elements().toList().map { Snippet(title = it.key, fileName = it.value) }

    private fun runInFront(action: () -> Unit) = viewModel.withDialog {
        val frontmostApp = MacHelp.getFrontmostApp()
        MacHelp.activateApp(Helper.PROGNAME)
        action()
        MacHelp.activateApp(frontmostApp)
    }

    override fun copySnippet(snippet: Snippet) = runInFront { paste(snippet.fileName) }

    override fun runPlugin(name: String) {
        Thread {
            val frontmostApp = MacHelp.getFrontmostApp()
            MacHelp.activateApp(Helper.PROGNAME)
            try {
                Thread.sleep(250)
            } catch (ignored: InterruptedException) {
            }
            PluginManager.callPlugin(name, copyFromClipboard())?.let { text ->
                SwingUtilities.invokeLater {
                    setContents(text)
                    MacHelp.activateApp(frontmostApp)
                }
            }
        }.start()
    }

    override fun launch(arguments: List<String>) {
        try {
            Runtime.getRuntime().exec(arguments.toTypedArray())
        } catch (ex: IOException) {
            LOGGER.log(Level.SEVERE, "Runtime.getRuntime().exec()", ex)
        }
    }

    override fun editList() = runInFront {
        showInEditor(viewModel.uiState.value.snippets)
        EditEntriesDialog(editorEntries).showDialog()
        viewModel.save(editorSnippets())
    }

    fun editContents(contents: String?, e: Entry?) {
        var localContents = contents
        var title: String? = ""
        var name = System.currentTimeMillis().toString()
        var headline = Messages.getString("TITLE_NEW_CONTENTS")
        if (e != null) {
            title = e.key
            name = e.value
            val f = FileHelper.createFilename(name)
            localContents = FileHelper.loadFile(f)
            headline = Messages.getString("TITLE_EDIT_CONTENTS")
        }
        val addEntryDialog = AddEntryDialog()
        if (addEntryDialog.showDialog(headline, title, localContents) == JOptionPane.OK_OPTION) {
            title = addEntryDialog.description
            val f = FileHelper.createFilename(name)
            if (FileHelper.saveFile(f, addEntryDialog.contents)) {
                if (e == null) {
                    viewModel.add(Snippet(title = title, fileName = name))
                } else {
                    e.key = title
                    viewModel.save(editorSnippets())
                }
            }
        }
    }

    override fun addFromClipboard() = runInFront { editContents(copyFromClipboard(), null) }

    override fun showInfo() = runInFront {
        val icon = UIHelper.getImageIcon(javaClass, PROGRAM_ICON)
        JOptionPane.showMessageDialog(
            null, AboutView(), Messages.getString("STR_ABOUT"),
            JOptionPane.INFORMATION_MESSAGE, icon
        )
    }

    override fun showSettings() = runInFront {
        val d = SettingsDialog()
        if (d.showDialog() == JOptionPane.OK_OPTION) {
            Helper.setSnippetsDir(d.snippetsDir)
            Helper.storeLookAndFeel(d.lookAndFeel)
            Helper.setMacOSXWorkaroundActive(d.isMacOSXWorkaroundActive)
            viewModel.reload()
        }
    }

    fun deleteEntry(e: Entry) {
        val f = FileHelper.createFilename(e.value)
        if (!f.delete()) {
            LOGGER.log(Level.SEVERE, String.format("%s not found", f.absolutePath))
        }
        editorEntries.removeElement(e)
        viewModel.save(editorSnippets())
    }

    override fun lostOwnership(clipboard: Clipboard, contents: Transferable) {
        LOGGER.info(contents.toString())
    }

    companion object {
        @JvmField
        val VERSION: String = getBundle("version").getString("VERSION")

        private const val PROGRAM_ICON = "com/thomaskuenneth/clip4moni/graphics/logo.png"
    }
}
