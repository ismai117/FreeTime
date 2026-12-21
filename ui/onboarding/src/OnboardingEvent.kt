package org.freetime.ui.onboarding

import com.slack.circuit.runtime.CircuitUiEvent
import org.freetime.designsystem.TimeField

sealed interface OnboardingEvent : CircuitUiEvent {
    data class SelectTimeField(val field: TimeField) : OnboardingEvent

    data class ChangeTime(val field: TimeField, val minutes: Int) : OnboardingEvent

    data class ToggleWorkDay(val day: Int) : OnboardingEvent

    data class SetGetReady(val minutes: Int) : OnboardingEvent

    data class OpenFixedItem(val id: Long) : OnboardingEvent

    data class PickChip(val name: String) : OnboardingEvent

    data class OwnTextChanged(val text: String) : OnboardingEvent

    data object AddOwn : OnboardingEvent

    data class SelectFixedTimeField(val field: TimeField) : OnboardingEvent

    data class ChangeFixedTime(val field: TimeField, val minutes: Int) : OnboardingEvent

    data class ToggleFixedDay(val day: Int) : OnboardingEvent

    data object CloseFixedItem : OnboardingEvent

    data object RemoveFixedItem : OnboardingEvent

    data object Continue : OnboardingEvent

    data object NavigateBack : OnboardingEvent
}
