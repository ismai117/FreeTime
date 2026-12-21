package org.freetime.ui.schedule

import com.slack.circuit.runtime.CircuitUiEvent

sealed interface ScheduleEvent : CircuitUiEvent {
    data object OpenSettings : ScheduleEvent
}
