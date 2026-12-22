package org.freetime.ui.onboarding

import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import com.slack.circuit.test.TestEventSink
import kotlin.test.Test
import org.freetime.designsystem.FtTheme
import routine.model.WEEKDAYS

@OptIn(ExperimentalTestApi::class)
// The phone layout: a phone-sized window.
class OnboardingScreenTest {
    private val events = TestEventSink<OnboardingEvent>()

    private fun workStep() = OnboardingState(
        step = OnboardingStep.WORK,
        stepLabel = "1 of 4",
        continueLabel = "Continue",
        times = TimesUi("From", "To", start = 9 * 60, end = 17 * 60, active = null),
        workDays = WEEKDAYS,
        getReady = null,
        fixedItems = emptyList(),
        chips = emptyList(),
        ownText = "",
        freeDay = null,
        fixedSheet = null,
        eventSink = events,
    )

    private fun ideasStep(ownText: String = "") = workStep().copy(
        step = OnboardingStep.IDEAS,
        stepLabel = "4 of 4",
        continueLabel = "See my schedule",
        times = null,
        chips = listOf(ChipUi("Muay Thai", selected = true), ChipUi("Cook", selected = false)),
        ownText = ownText,
    )

    private fun fixedStepWithGymOpen() = workStep().copy(
        step = OnboardingStep.FIXED_ROUTINE,
        stepLabel = "3 of 4",
        times = null,
        fixedItems = listOf(FixedRow(1, "Gym", "07:00 – 08:30, Mon to Fri")),
        fixedSheet = FixedSheetUi("Gym", TimesUi("From", "To", 7 * 60, 8 * 60 + 30, null), WEEKDAYS),
    )

    @Test
    fun `GIVEN the work step WHEN it shows THEN it asks about work with the step number`() = runDesktopComposeUiTest(width = 400, height = 860) {
        setContent { FtTheme(dark = false) { OnboardingScreen(Modifier, workStep()) } }

        onNodeWithText("When are you at work?").assertIsDisplayed()
        onNodeWithText("1 of 4").assertIsDisplayed()
    }

    @Test
    fun `GIVEN the work step WHEN Continue is tapped THEN it asks to continue`() = runDesktopComposeUiTest(width = 400, height = 860) {
        setContent { FtTheme(dark = false) { OnboardingScreen(Modifier, workStep()) } }

        onNodeWithText("Continue").performClick()

        events.assertEvent(OnboardingEvent.Continue)
    }

    @Test
    fun `GIVEN weekdays are workdays WHEN Monday is tapped THEN it asks to change Monday`() = runDesktopComposeUiTest(width = 400, height = 860) {
        setContent { FtTheme(dark = false) { OnboardingScreen(Modifier, workStep()) } }

        onNodeWithContentDescription("Monday").assertIsSelected()
        onNodeWithContentDescription("Saturday").assertIsNotSelected()
        onNodeWithContentDescription("Monday").performClick()

        events.assertEvent(OnboardingEvent.ToggleWorkDay(0))
    }

    @Test
    fun `GIVEN any step WHEN back is tapped THEN it asks to go back`() = runDesktopComposeUiTest(width = 400, height = 860) {
        setContent { FtTheme(dark = false) { OnboardingScreen(Modifier, workStep()) } }

        onNodeWithContentDescription("Back").performClick()

        events.assertEvent(OnboardingEvent.NavigateBack)
    }

    @Test
    fun `GIVEN the ideas step WHEN Cook is tapped THEN it asks to pick Cook`() = runDesktopComposeUiTest(width = 400, height = 860) {
        setContent { FtTheme(dark = false) { OnboardingScreen(Modifier, ideasStep()) } }

        onNodeWithText("See my schedule").assertIsDisplayed()
        onNodeWithText("Cook").performClick()

        events.assertEvent(OnboardingEvent.PickChip("Cook"))
    }

    @Test
    fun `GIVEN an idea of my own is typed WHEN Add is tapped THEN it asks to add it`() = runDesktopComposeUiTest(width = 400, height = 860) {
        setContent { FtTheme(dark = false) { OnboardingScreen(Modifier, ideasStep(ownText = "Calligraphy")) } }

        onNodeWithText("Add").performClick()

        events.assertEvent(OnboardingEvent.AddOwn)
    }

    @Test
    fun `GIVEN Gym is open WHEN Remove is tapped THEN it asks to remove it`() = runDesktopComposeUiTest(width = 400, height = 860) {
        setContent { FtTheme(dark = false) { OnboardingScreen(Modifier, fixedStepWithGymOpen()) } }

        onNodeWithText("Remove").performClick()

        events.assertEvent(OnboardingEvent.RemoveFixedItem)
    }

    @Test
    fun `GIVEN Gym is open WHEN Done is tapped THEN it asks to close it`() = runDesktopComposeUiTest(width = 400, height = 860) {
        setContent { FtTheme(dark = false) { OnboardingScreen(Modifier, fixedStepWithGymOpen()) } }

        onNodeWithText("Done").performClick()

        events.assertEvent(OnboardingEvent.CloseFixedItem)
    }
}
