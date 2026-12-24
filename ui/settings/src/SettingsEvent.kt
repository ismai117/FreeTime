package org.freetime.ui.settings

import com.slack.circuit.runtime.CircuitUiEvent
import settings.model.ThemeMode

sealed interface SettingsEvent : CircuitUiEvent {
    data class OpenSetupStep(val step: Int) : SettingsEvent

    data class SetThemeMode(val mode: ThemeMode) : SettingsEvent

    data object RestartSetup : SettingsEvent

    data object NavigateBack : SettingsEvent
}
