package org.freetime.ui.schedule

import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import com.slack.circuit.test.TestEventSink
import kotlin.test.Test
import org.freetime.designsystem.FtTheme
import org.freetime.ui.schedule.components.AgendaUi
import routine.model.Routine
import routine.model.WorkHours
import schedule.model.Now
import schedule.model.Week

@OptIn(ExperimentalTestApi::class)
class ScheduleScreenTest {
    private val events = TestEventSink<ScheduleEvent>()
    private val today = Now.date()

    // Work every day from 9 to 5, so each day on screen has a free evening from 5pm to 10pm.
    private val agenda = AgendaUi(
        week = Week(Routine(work = WorkHours(days = (0..6).toSet()), fixed = emptyList(), setupDone = true), emptyList()),
        proposal = null,
        today = today,
        now = 12 * 60,
        firstDate = today,
        dayCount = 3,
        bottomPadding = 24,
    )

    private fun state(overlay: ScheduleOverlay = ScheduleOverlay.None) = ScheduleState(
        agenda = agenda,
        monthTitle = "December",
        scrollRequest = null,
        overlay = overlay,
        // The agenda reports which day is on screen as it lays out; these tests are about taps.
        eventSink = { if (it !is ScheduleEvent.VisibleDateChanged && it !is ScheduleEvent.ScrollSettled) events(it) },
    )

    @Test
    fun `GIVEN the schedule WHEN Settings is tapped THEN it asks to open Settings`() = runDesktopComposeUiTest(width = 400, height = 860) {
        setContent { FtTheme(dark = false) { ScheduleScreen(Modifier, state()) } }

        onNodeWithContentDescription("Settings").performClick()

        events.assertEvent(ScheduleEvent.OpenSettings)
    }

    @Test
    fun `GIVEN a free evening WHEN it is tapped THEN it asks to add a plan from 5pm`() = runDesktopComposeUiTest(width = 400, height = 860) {
        setContent { FtTheme(dark = false) { ScheduleScreen(Modifier, state()) } }

        onAllNodesWithText("5 h free").onFirst().performClick()

        events.assertEvent { it is ScheduleEvent.TapFreeTime && it.start == 17 * 60 && it.end == 22 * 60 }
    }

    @Test
    fun `GIVEN a new plan WHEN Add is tapped THEN it asks to save it`() = runDesktopComposeUiTest(width = 400, height = 860) {
        val sheet = ScheduleOverlay.PlanSheet(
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
        setContent { FtTheme(dark = false) { ScheduleScreen(Modifier, state(sheet)) } }

        onNodeWithText("Add to Tuesday").performClick()

        events.assertEvent(ScheduleEvent.SaveDraft)
    }

    @Test
    fun `GIVEN a saved plan is open WHEN Can't make it is tapped THEN it asks for another time`() = runDesktopComposeUiTest(width = 400, height = 860) {
        val sheet = ScheduleOverlay.PlanSheet(
            name = "Read",
            ideas = listOf("Muay Thai", "Read"),
            start = 17 * 60,
            end = 18 * 60,
            activeField = null,
            weekly = false,
            repeatLabel = "Every Monday",
            clash = null,
            saveLabel = "Save",
            editing = true,
        )
        setContent { FtTheme(dark = false) { ScheduleScreen(Modifier, state(sheet)) } }

        onNodeWithText("Can't make it, find another time").performClick()

        events.assertEvent(ScheduleEvent.CantMakeIt)
    }

    @Test
    fun `GIVEN a suggested move WHEN Move it is tapped THEN it asks to move the plan`() = runDesktopComposeUiTest(width = 400, height = 860) {
        val move = ScheduleOverlay.Move("Move Read to Thursday?", "Same time, and nothing else is planned then.")
        setContent { FtTheme(dark = false) { ScheduleScreen(Modifier, state(move)) } }

        onNodeWithText("Move Read to Thursday?").assertIsDisplayed()
        onNodeWithText("Move it").performClick()

        events.assertEvent(ScheduleEvent.Accept)
    }
}
