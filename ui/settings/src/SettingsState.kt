package org.freetime.ui.settings

import appearance.model.ThemeMode
import com.slack.circuit.runtime.CircuitUiState

data class SettingsState(
    val rows: List<SettingsRow>,
    val themeMode: ThemeMode,
    val planForMe: Boolean,
    // Null when Plan for me is off.
    val aiModel: AiModelUi?,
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
