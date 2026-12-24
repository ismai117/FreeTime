package org.freetime.ui.settings

import com.slack.circuit.runtime.CircuitUiState
import settings.model.ThemeMode

data class SettingsState(
    val rows: List<SettingsRow>,
    // The saved choice. SYSTEM means follow the phone, which the screen works out.
    val themeMode: ThemeMode,
    val eventSink: (SettingsEvent) -> Unit,
) : CircuitUiState

data class SettingsRow(
    val title: String,
    val value: String,
    val step: Int,
)
