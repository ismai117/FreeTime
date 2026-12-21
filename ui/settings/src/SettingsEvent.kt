package org.freetime.ui.settings

import appearance.model.ThemeMode
import com.slack.circuit.runtime.CircuitUiEvent

sealed interface SettingsEvent : CircuitUiEvent {
    data class OpenSetupStep(val step: Int) : SettingsEvent

    data class SetThemeMode(val mode: ThemeMode) : SettingsEvent

    data class SetPlanForMe(val enabled: Boolean) : SettingsEvent

    data class AiModel(val action: AiModelAction) : SettingsEvent

    data object RestartSetup : SettingsEvent

    data object NavigateBack : SettingsEvent
}
