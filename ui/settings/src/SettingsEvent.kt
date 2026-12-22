package org.freetime.ui.settings

import com.slack.circuit.runtime.CircuitUiEvent
import settings.model.ThemeMode

sealed interface SettingsEvent : CircuitUiEvent {
    data class OpenSetupStep(val step: Int) : SettingsEvent

    // Desktop: shows a setup step beside the list instead of opening it. Null closes it.
    data class SelectStep(val step: Int?) : SettingsEvent

    data class SetThemeMode(val mode: ThemeMode) : SettingsEvent

    data class SetPlanForMe(val enabled: Boolean) : SettingsEvent

    data class AiModel(val action: AiModelAction) : SettingsEvent

    data object RestartSetup : SettingsEvent

    data object NavigateBack : SettingsEvent
}
