package org.freetime.ui.schedule

import com.slack.circuit.runtime.CircuitUiState
import kotlinx.datetime.LocalDate
import org.freetime.designsystem.TimeField
import org.freetime.ui.schedule.components.AgendaUi

data class ScheduleState(
    val agenda: AgendaUi,
    val monthTitle: String,
    // The day the user is looking at. The desktop week view shows the week it's in.
    val visibleDate: LocalDate,
    val scrollRequest: ScrollRequest?,
    val overlay: ScheduleOverlay,
    val planForMe: Boolean,
    val eventSink: (ScheduleEvent) -> Unit,
) : CircuitUiState

data class ScrollRequest(
    val date: LocalDate,
    val animate: Boolean,
    val id: Int,
)

sealed interface ScheduleOverlay {
    data object None : ScheduleOverlay

    data class DatePicker(
        val year: Int,
        val month: Int,
        val showMonths: Boolean,
        val selected: LocalDate,
        val today: LocalDate,
    ) : ScheduleOverlay

    data class PlanSheet(
        val name: String,
        val ideas: List<String>,
        val start: Int,
        val end: Int,
        val activeField: TimeField?,
        val weekly: Boolean,
        val repeatLabel: String,
        val clash: String?,
        val saveLabel: String,
        val editing: Boolean,
    ) : ScheduleOverlay

    data class Goal(
        val text: String,
        val examples: List<String>,
        val finding: Boolean,
    ) : ScheduleOverlay

    data class Review(
        val title: String,
        val why: String,
        val sessions: List<SessionChip>,
        val acceptLabel: String,
    ) : ScheduleOverlay

    data class Move(
        val title: String,
        val why: String,
    ) : ScheduleOverlay
}

data class SessionChip(
    val label: String,
    val description: String,
    val date: LocalDate,
)
