package org.freetime.ui.schedule

import com.slack.circuit.runtime.CircuitUiState

data class ScheduleState(
    val eventSink: (ScheduleEvent) -> Unit,
) : CircuitUiState
