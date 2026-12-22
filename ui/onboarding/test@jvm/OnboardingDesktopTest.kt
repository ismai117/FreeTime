package org.freetime.ui.onboarding

import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import kotlin.test.Test
import org.freetime.designsystem.FtTheme
import routine.model.WEEKDAYS

// The desktop layout: the step, with a live preview of the day beside it.
@OptIn(ExperimentalTestApi::class)
class OnboardingDesktopTest {
    private val day = FreeDayUi(
        label = "5 h free on a workday",
        segments = listOf(
            DaySegment(SegmentKind.Sleep, 28),
            DaySegment(SegmentKind.Fixed, 6),
            DaySegment(SegmentKind.TooShort, 2),
            DaySegment(SegmentKind.Work, 32),
            DaySegment(SegmentKind.Free, 20),
            DaySegment(SegmentKind.Sleep, 8),
        ),
    )

    @Test
    fun `GIVEN the work step on desktop WHEN it shows THEN the day preview shows how the day is spent`() =
        runDesktopComposeUiTest(width = 1280, height = 800) {
            val state = OnboardingState(
                step = OnboardingStep.WORK,
                stepLabel = "1 of 4",
                continueLabel = "Continue",
                times = TimesUi("From", "To", start = 9 * 60, end = 17 * 60, active = null),
                workDays = WEEKDAYS,
                getReady = null,
                fixedItems = emptyList(),
                chips = emptyList(),
                ownText = "",
                freeDay = day,
                fixedSheet = null,
                eventSink = {},
            )
            setContent { FtTheme(dark = false) { OnboardingScreen(Modifier, state) } }

            onNodeWithText("When are you at work?").assertIsDisplayed()
            onNodeWithText("Your workday").assertIsDisplayed()
            onNodeWithText("5 h free on a workday").assertIsDisplayed()
            onNodeWithText("Free time").assertIsDisplayed()
            onNodeWithText("8 h").assertIsDisplayed()
        }
}
