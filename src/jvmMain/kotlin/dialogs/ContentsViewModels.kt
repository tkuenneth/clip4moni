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
