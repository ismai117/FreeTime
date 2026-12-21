package org.freetime.ui.settings

import com.slack.circuit.runtime.CircuitUiEvent

sealed interface SettingsEvent : CircuitUiEvent {
    data object RestartSetup : SettingsEvent

    data object NavigateBack : SettingsEvent
}
