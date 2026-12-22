package org.freetime.ui.schedule

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.dp
import com.slack.circuit.test.TestEventSink
import kotlin.test.Test
import kotlin.test.assertTrue
import org.freetime.designsystem.FtTheme
import org.freetime.ui.schedule.components.AgendaUi
import routine.model.Routine
import routine.model.WorkHours
import schedule.model.Now
import schedule.model.Week

@OptIn(ExperimentalTestApi::class)
class ScheduleAdaptiveTest {
    private val events = TestEventSink<ScheduleEvent>()
    private val today = Now.date()
    private val agenda = AgendaUi(
        week = Week(Routine(work = WorkHours(days = (0..6).toSet()), fixed = emptyList(), setupDone = true), emptyList()),
        proposal = null,
        reviewing = false,
        today = today,
        now = 12 * 60,
        firstDate = today,
        dayCount = 3,
        bottomPadding = 116,
    )
    private val newPlan = ScheduleOverlay.PlanSheet(
        name = "Muay Thai",
        ideas = listOf("Muay Thai", "Read"),
        start = 17 * 60,
        end = 18 * 60 + 30,
        activeField = null,
        weekly = false,
        repeatLabel = "Every Tuesday",
        clash = null,
        saveLabel = "Add to Tuesday",
        editing = false,
    )

    private fun state(overlay: ScheduleOverlay = ScheduleOverlay.None) = ScheduleState(
        agenda = agenda,
        monthTitle = "December",
        visibleDate = today,
        scrollRequest = null,
        overlay = overlay,
        planForMe = true,
        // The agenda reports which day is on screen as it lays out; these tests are about taps and keys.
        eventSink = { if (it !is ScheduleEvent.VisibleDateChanged && it !is ScheduleEvent.ScrollSettled) events(it) },
    )

    @Test
    fun `GIVEN a phone-sized window WHEN a new plan is open THEN it opens from the bottom across the width`() =
        runDesktopComposeUiTest(width = 400, height = 860) {
            setContent { FtTheme(dark = false) { ScheduleScreen(Modifier, state(newPlan)) } }

            val add = onNodeWithText("Add to Tuesday").getBoundsInRoot()
            assertTrue(add.left < 40.dp, "The button should start near the left edge, but starts at ${add.left}")
        }

    @Test
    fun `GIVEN a desktop-sized window WHEN a new plan is open THEN it shows in the panel beside the week`() =
        runDesktopComposeUiTest(width = 1280, height = 800) {
            setContent { FtTheme(dark = false) { ScheduleScreen(Modifier, state(newPlan)) } }

            val add = onNodeWithText("Add to Tuesday").getBoundsInRoot()
            val free = onAllNodesWithText("5 h free").onFirst().getBoundsInRoot()
            assertTrue(add.left > 640.dp, "The panel should be on the right, but starts at ${add.left}")
            assertTrue(free.right < add.left, "The agenda should be beside the panel")
        }

    @Test
    fun `GIVEN a desktop-sized window WHEN nothing is open THEN the week shows with Plan for me beside it`() =
        runDesktopComposeUiTest(width = 1280, height = 800) {
            setContent { FtTheme(dark = false) { ScheduleScreen(Modifier, state()) } }

            onNodeWithText("Mon").assertExists()
            onNodeWithText("Sun").assertExists()
            onNodeWithText("Plan for me").assertExists()
            onNodeWithText("What do you want time for?").performClick()

            events.assertEvent(ScheduleEvent.OpenGoal)
        }

    @Test
    fun `GIVEN Plan for me is off WHEN the desktop week shows THEN there is no panel`() =
        runDesktopComposeUiTest(width = 1280, height = 800) {
            setContent { FtTheme(dark = false) { ScheduleScreen(Modifier, state().copy(planForMe = false)) } }

            onNodeWithText("Mon").assertExists()
            onNodeWithText("Plan for me").assertDoesNotExist()
            onNodeWithText("Tap a free slot in the week to add a plan yourself.").assertDoesNotExist()
        }

    @Test
    fun `GIVEN a desktop-sized window WHEN next is tapped THEN it asks for the next week`() =
        runDesktopComposeUiTest(width = 1280, height = 800) {
            setContent { FtTheme(dark = false) { ScheduleScreen(Modifier, state()) } }

            onNodeWithContentDescription("Next week").performClick()

            events.assertEvent(ScheduleEvent.NextWeek)
        }

    @Test
    fun `GIVEN a phone-sized window WHEN the right arrow is pressed THEN it asks for the next day`() =
        runDesktopComposeUiTest(width = 400, height = 860) {
            setContent { FtTheme(dark = false) { ScheduleScreen(Modifier, state()) } }

            onRoot().performKeyInput { pressKey(Key.DirectionRight) }

            events.assertEvent(ScheduleEvent.NextDay)
        }

    @Test
    fun `GIVEN the desktop week WHEN the right arrow is pressed THEN it asks for the next week`() = runDesktopComposeUiTest {
        setContent { FtTheme(dark = false) { ScheduleScreen(Modifier, state()) } }

        onRoot().performKeyInput { pressKey(Key.DirectionRight) }

        events.assertEvent(ScheduleEvent.NextWeek)
    }

    @Test
    fun `GIVEN nothing is open WHEN T is pressed THEN it asks for today`() = runDesktopComposeUiTest {
        setContent { FtTheme(dark = false) { ScheduleScreen(Modifier, state()) } }

        onRoot().performKeyInput { pressKey(Key.T) }

        events.assertEvent(ScheduleEvent.GoToToday)
    }

    @Test
    fun `GIVEN nothing is open WHEN Ctrl K is pressed THEN it asks to open Plan for me`() = runDesktopComposeUiTest {
        setContent { FtTheme(dark = false) { ScheduleScreen(Modifier, state()) } }

        onRoot().performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.K) } }

        events.assertEvent(ScheduleEvent.OpenGoal)
    }

    @Test
    fun `GIVEN nothing is open WHEN Ctrl comma is pressed THEN it asks to open Settings`() = runDesktopComposeUiTest {
        setContent { FtTheme(dark = false) { ScheduleScreen(Modifier, state()) } }

        onRoot().performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.Comma) } }

        events.assertEvent(ScheduleEvent.OpenSettings)
    }

    @Test
    fun `GIVEN a new plan is open WHEN Escape is pressed THEN it asks to close it`() = runDesktopComposeUiTest {
        setContent { FtTheme(dark = false) { ScheduleScreen(Modifier, state(newPlan)) } }

        onRoot().performKeyInput { pressKey(Key.Escape) }

        events.assertEvent(ScheduleEvent.Close)
    }

    @Test
    fun `GIVEN a new plan is open WHEN T is pressed THEN nothing happens so typing isn't interrupted`() =
        runDesktopComposeUiTest {
            setContent { FtTheme(dark = false) { ScheduleScreen(Modifier, state(newPlan)) } }

            onRoot().performKeyInput { pressKey(Key.T) }

            events.assertNoEvents()
        }
}
