package org.freetime.ui.onboarding

import com.slack.circuit.runtime.CircuitUiState

data class OnboardingState(
    val step: OnboardingStep,
    val stepNumber: Int,
    val stepCount: Int,
    val eventSink: (OnboardingEvent) -> Unit,
) : CircuitUiState {
    val isLastStep: Boolean get() = stepNumber == stepCount
}

/** The setup steps, in order. */
enum class OnboardingStep(val question: String) {
    WORK("When are you at work?"),
    SLEEP("When do you sleep?"),
    FIXED_ROUTINE("Anything else you do every week?"),
    IDEAS("What would you do with free time?"),
}
