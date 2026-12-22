package org.freetime.ui.settings

import com.slack.circuit.runtime.CircuitUiState
import settings.model.ThemeMode

data class SettingsState(
    val rows: List<SettingsRow>,
    // The saved choice. SYSTEM means follow the phone, which the screen works out.
    val themeMode: ThemeMode,
    val planForMe: Boolean,
    // Null when Plan for me is off.
    val aiModel: AiModelUi?,
    // On desktop, the setup step being changed in the pane beside the list. Null when none is open.
    val selectedStep: Int?,
    val eventSink: (SettingsEvent) -> Unit,
) : CircuitUiState

data class SettingsRow(
    val title: String,
    val value: String,
    val step: Int,
)

data class AiModelUi(
    val status: String,
    val action: AiModelAction?,
    // 0 to 1 while downloading.
    val progress: Float?,
)

enum class AiModelAction(val label: String) {
    DOWNLOAD("Download"),
    CONTINUE("Continue"),
    CANCEL("Cancel"),
    REMOVE("Remove"),
    TRY_AGAIN("Try again"),
}
