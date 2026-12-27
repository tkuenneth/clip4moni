/*
 * ContentsViewModels.kt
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

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.ViewModel
import com.thomaskuenneth.clip4moni.StringUtils
import java.util.regex.PatternSyntaxException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ShowContentsUiState(val text: String, val isDecoded: Boolean)

class ShowContentsViewModel(private val contents: String) : ViewModel() {

    private val _uiState = MutableStateFlow(ShowContentsUiState(text = contents, isDecoded = false))
    val uiState: StateFlow<ShowContentsUiState> = _uiState.asStateFlow()

    fun setDecoded(isDecoded: Boolean) {
        _uiState.value = ShowContentsUiState(
            text = if (isDecoded) StringUtils.decode(contents) else contents,
            isDecoded = isDecoded,
        )
    }
}

enum class ReplaceError { Expression, Replacement }

class ReplaceViewModel(private val contents: String) : ViewModel() {

    val expression = TextFieldState()
    val replacement = TextFieldState()

    private val _error = MutableStateFlow<ReplaceError?>(null)
    val error: StateFlow<ReplaceError?> = _error.asStateFlow()

    fun replace(): String? {
        _error.value = null
        return try {
            Regex(expression.text.toString()).replace(contents, replacement.text.toString())
        } catch (_: PatternSyntaxException) {
            fail(ReplaceError.Expression)
        } catch (_: IllegalArgumentException) {
            fail(ReplaceError.Replacement)
        } catch (_: IndexOutOfBoundsException) {
            fail(ReplaceError.Replacement)
        }
    }

    private fun fail(error: ReplaceError): String? {
        _error.value = error
        return null
    }
}
