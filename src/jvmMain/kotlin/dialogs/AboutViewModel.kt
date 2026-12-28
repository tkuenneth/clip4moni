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

import androidx.lifecycle.ViewModel
import com.thomaskuenneth.clip4moni.SystemInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AboutUiState(val systemInfo: SystemInfo, val showLicenses: Boolean = false)

class AboutViewModel(systemInfo: SystemInfo) : ViewModel() {

    private val _uiState = MutableStateFlow(AboutUiState(systemInfo))
    val uiState: StateFlow<AboutUiState> = _uiState.asStateFlow()

    fun showLicenses(show: Boolean) {
        _uiState.update { it.copy(showLicenses = show) }
    }
}
