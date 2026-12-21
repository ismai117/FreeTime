package org.freetime.ui.onboarding

import com.slack.circuit.runtime.CircuitUiEvent

sealed interface OnboardingEvent : CircuitUiEvent {
    data object Continue : OnboardingEvent

    data object NavigateBack : OnboardingEvent
}
