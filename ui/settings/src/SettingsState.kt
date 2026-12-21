package org.freetime.ui.settings

import com.slack.circuit.runtime.CircuitUiState

data class SettingsState(
    val eventSink: (SettingsEvent) -> Unit,
) : CircuitUiState
