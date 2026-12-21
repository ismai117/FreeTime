package org.freetime.ui.onboarding

import com.slack.circuit.runtime.CircuitUiState
import org.freetime.designsystem.TimeField

data class OnboardingState(
    val step: OnboardingStep,
    val stepLabel: String,
    val continueLabel: String,
    val times: TimesUi?,
    val workDays: Set<Int>,
    val getReady: Int?,
    val fixedItems: List<FixedRow>,
    val chips: List<ChipUi>,
    val ownText: String,
    val freeDay: FreeDayUi?,
    val fixedSheet: FixedSheetUi?,
    val eventSink: (OnboardingEvent) -> Unit,
) : CircuitUiState

enum class OnboardingStep(val number: Int, val question: String) {
    WORK(1, "When are you at work?"),
    SLEEP(2, "When do you sleep?"),
    FIXED_ROUTINE(3, "Anything else you do every week?"),
    IDEAS(4, "What would you do with free time?"),
    ;

    companion object {
        fun of(number: Int): OnboardingStep = entries.first { it.number == number.coerceIn(1, entries.size) }
    }
}

data class TimesUi(
    val startLabel: String,
    val endLabel: String,
    val start: Int,
    val end: Int,
    val active: TimeField?,
)

data class FixedRow(
    val id: Long,
    val name: String,
    val summary: String,
)

data class ChipUi(
    val label: String,
    val selected: Boolean,
)

data class FreeDayUi(
    val label: String,
    val segments: List<DaySegment>,
)

data class DaySegment(
    val kind: SegmentKind,
    val quarters: Int,
)

enum class SegmentKind { Free, TooShort, Sleep, Fixed, Work }

data class FixedSheetUi(
    val name: String,
    val times: TimesUi,
    val days: Set<Int>,
)
