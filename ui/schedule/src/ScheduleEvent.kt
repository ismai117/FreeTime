package org.freetime.ui.schedule

import com.slack.circuit.runtime.CircuitUiEvent
import kotlinx.datetime.LocalDate
import org.freetime.designsystem.TimeField

sealed interface ScheduleEvent : CircuitUiEvent {
    data class VisibleDateChanged(val date: LocalDate) : ScheduleEvent

    data object ScrollSettled : ScheduleEvent

    data object PreviousDay : ScheduleEvent

    data object NextDay : ScheduleEvent

    data object PreviousWeek : ScheduleEvent

    data object NextWeek : ScheduleEvent

    data object GoToToday : ScheduleEvent

    data object OpenSettings : ScheduleEvent

    data object Close : ScheduleEvent

    data object OpenDatePicker : ScheduleEvent

    data object ToggleMonths : ScheduleEvent

    data object PickerBack : ScheduleEvent

    data object PickerForward : ScheduleEvent

    data class PickMonth(val month: Int) : ScheduleEvent

    data class PickDate(val date: LocalDate) : ScheduleEvent

    data class TapFreeTime(val date: LocalDate, val start: Int, val end: Int) : ScheduleEvent

    data class TapPlan(val planId: Long, val date: LocalDate) : ScheduleEvent

    data class DraftNameChanged(val name: String) : ScheduleEvent

    data class SelectDraftField(val field: TimeField) : ScheduleEvent

    data class ChangeDraftTime(val field: TimeField, val minutes: Int) : ScheduleEvent

    data object ToggleWeekly : ScheduleEvent

    data object SaveDraft : ScheduleEvent

    data object RemoveDraft : ScheduleEvent

    data object CantMakeIt : ScheduleEvent

    data object OpenGoal : ScheduleEvent

    data class GoalChanged(val text: String) : ScheduleEvent

    data object FindTime : ScheduleEvent

    data class DropSuggestion(val id: Int) : ScheduleEvent

    data class ShowDay(val date: LocalDate) : ScheduleEvent

    data object Accept : ScheduleEvent

    data object AnotherTime : ScheduleEvent
}
