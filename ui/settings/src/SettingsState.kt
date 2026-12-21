package org.freetime.ui.settings

import appearance.model.ThemeMode
import com.slack.circuit.runtime.CircuitUiState

data class SettingsState(
    val rows: List<SettingsRow>,
    val themeMode: ThemeMode,
    val planForMe: Boolean,
    val eventSink: (SettingsEvent) -> Unit,
) : CircuitUiState

data class SettingsRow(
    val title: String,
    val value: String,
    val step: Int,
)
