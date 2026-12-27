/*
 * AboutViewModel.kt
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
