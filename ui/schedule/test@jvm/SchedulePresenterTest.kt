package org.freetime.ui.schedule

import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.presenterTestOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.plus
import org.freetime.core.screenkeys.ScheduleScreenKey
import org.freetime.core.screenkeys.SettingsScreenKey
import org.freetime.testfixtures.FakeGoalRepository
import org.freetime.testfixtures.FakePlanRepository
import org.freetime.testfixtures.FakeRoutineRepository
import org.freetime.testfixtures.FakeSettingsRepository
import org.freetime.testfixtures.awaitUntil
import routine.model.Routine
import routine.model.WorkHours
import schedule.model.Now
import schedule.model.Plan
import schedule.model.SlotKind

class SchedulePresenterTest {
    private val navigator = FakeNavigator(ScheduleScreenKey)

    // Work every day from 9 to 5 and sleep from 10pm, so every evening has 5pm to 10pm free,
    // whatever day the tests run on.
    private val routines = FakeRoutineRepository(
        Routine(work = WorkHours(days = (0..6).toSet()), fixed = emptyList(), setupDone = true),
    )
    private val plans = FakePlanRepository()
    private val goals = FakeGoalRepository()
    private val settings = FakeSettingsRepository(planForMeEnabled = true)

    private val tomorrow = Now.date().plus(1, DateTimeUnit.DAY)
    private val evening = 17 * 60

    private suspend fun schedule(block: suspend com.slack.circuit.test.CircuitReceiveTurbine<ScheduleState>.() -> Unit) =
        presenterTestOf({ SchedulePresenter(navigator, routines, plans, goals, settings) }, block = block)

    @Test
    fun `GIVEN a routine WHEN the schedule opens THEN each day shows work and the free evening`() = runTest {
        schedule {
            val agenda = awaitItem().agenda
            val rows = agenda.day(tomorrow).rows

            assertTrue(rows.any { it.kind == SlotKind.Work && it.start == 9 * 60 && it.end == 17 * 60 })
            assertTrue(rows.any { it.kind == SlotKind.Free && it.start == evening && it.end == 22 * 60 })
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN the schedule WHEN Settings is tapped THEN Settings opens`() = runTest {
        schedule {
            awaitItem().eventSink(ScheduleEvent.OpenSettings)

            assertEquals(SettingsScreenKey, navigator.awaitNextScreen())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN a free evening WHEN it is tapped THEN a new plan opens at that time`() = runTest {
        schedule {
            awaitItem().eventSink(ScheduleEvent.TapFreeTime(tomorrow, evening, 22 * 60))

            val sheet = assertIs<ScheduleOverlay.PlanSheet>(awaitUntil { it.overlay is ScheduleOverlay.PlanSheet }.overlay)
            assertEquals(evening, sheet.start)
            assertEquals(evening + 90, sheet.end)
            assertEquals(false, sheet.editing)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN a new plan WHEN an idea is picked and saved THEN the plan is added to that day`() = runTest {
        schedule {
            awaitItem().eventSink(ScheduleEvent.TapFreeTime(tomorrow, evening, 22 * 60))
            awaitUntil { it.overlay is ScheduleOverlay.PlanSheet }.eventSink(ScheduleEvent.DraftNameChanged("Muay Thai"))
            awaitUntil { (it.overlay as? ScheduleOverlay.PlanSheet)?.name == "Muay Thai" }.eventSink(ScheduleEvent.SaveDraft)

            awaitUntil { it.overlay == ScheduleOverlay.None }
            val saved = plans.plans.value.orEmpty().single()
            assertEquals("Muay Thai", saved.name)
            assertEquals(tomorrow, saved.date)
            assertEquals(evening, saved.start)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN a new plan with no name WHEN it is saved THEN nothing is added`() = runTest {
        schedule {
            awaitItem().eventSink(ScheduleEvent.TapFreeTime(tomorrow, evening, 22 * 60))
            awaitUntil { it.overlay is ScheduleOverlay.PlanSheet }.eventSink(ScheduleEvent.SaveDraft)

            assertTrue(plans.plans.value.orEmpty().isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN a plan WHEN Can't make it is tapped and the move is accepted THEN it moves to another day`() = runTest {
        plans.update { listOf(Plan(1, "Read", evening, 60, weekday = null, date = tomorrow)) }
        schedule {
            awaitItem().eventSink(ScheduleEvent.TapPlan(planId = 1, date = tomorrow))
            awaitUntil { (it.overlay as? ScheduleOverlay.PlanSheet)?.editing == true }.eventSink(ScheduleEvent.CantMakeIt)

            val moving = awaitUntil { it.overlay is ScheduleOverlay.Move }
            assertTrue(assertIs<ScheduleOverlay.Move>(moving.overlay).title.startsWith("Move Read to "))
            moving.eventSink(ScheduleEvent.Accept)

            awaitUntil { it.overlay == ScheduleOverlay.None }
            val moved = plans.plans.value.orEmpty().single()
            assertEquals("Read", moved.name)
            assertTrue(moved.date > tomorrow)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN Plan for me is on WHEN asked for Muay Thai 3 times a week THEN 3 sessions are suggested and nothing is added yet`() =
        runTest {
            schedule {
                awaitUntil { it.planForMe }.eventSink(ScheduleEvent.OpenGoal)
                awaitUntil { it.overlay is ScheduleOverlay.Goal }.eventSink(ScheduleEvent.GoalChanged("Muay Thai 3 times a week"))
                awaitUntil { (it.overlay as? ScheduleOverlay.Goal)?.text?.isNotEmpty() == true }.eventSink(ScheduleEvent.FindTime)

                val review = assertIs<ScheduleOverlay.Review>(awaitUntil { it.overlay is ScheduleOverlay.Review }.overlay)
                assertEquals("Muay Thai, 3 times a week", review.title)
                assertEquals(3, review.sessions.size)
                assertEquals(listOf("Muay Thai 3 times a week"), goals.reads)
                assertTrue(plans.plans.value.orEmpty().isEmpty())
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `GIVEN suggested sessions WHEN they are accepted THEN they are added`() = runTest {
        schedule {
            awaitUntil { it.planForMe }.eventSink(ScheduleEvent.OpenGoal)
            awaitUntil { it.overlay is ScheduleOverlay.Goal }.eventSink(ScheduleEvent.GoalChanged("Muay Thai 3 times a week"))
            awaitUntil { (it.overlay as? ScheduleOverlay.Goal)?.text?.isNotEmpty() == true }.eventSink(ScheduleEvent.FindTime)
            awaitUntil { it.overlay is ScheduleOverlay.Review }.eventSink(ScheduleEvent.Accept)

            awaitUntil { it.overlay == ScheduleOverlay.None }
            val added = plans.plans.value.orEmpty()
            assertEquals(3, added.size)
            assertTrue(added.all { it.name == "Muay Thai" })
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN suggested sessions WHEN Not now is tapped THEN nothing is added`() = runTest {
        schedule {
            awaitUntil { it.planForMe }.eventSink(ScheduleEvent.OpenGoal)
            awaitUntil { it.overlay is ScheduleOverlay.Goal }.eventSink(ScheduleEvent.GoalChanged("Read twice a week"))
            awaitUntil { (it.overlay as? ScheduleOverlay.Goal)?.text?.isNotEmpty() == true }.eventSink(ScheduleEvent.FindTime)
            awaitUntil { it.overlay is ScheduleOverlay.Review }.eventSink(ScheduleEvent.Close)

            awaitUntil { it.overlay == ScheduleOverlay.None }
            assertTrue(plans.plans.value.orEmpty().isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN Plan for me is off WHEN the schedule opens THEN Plan for me can't be opened`() = runTest {
        settings.setPlanForMeEnabled(false)
        schedule {
            awaitUntil { !it.planForMe }.eventSink(ScheduleEvent.OpenGoal)

            val later = cancelAndConsumeRemainingEvents()
                .filterIsInstance<app.cash.turbine.Event.Item<ScheduleState>>()
            assertTrue(later.all { it.value.overlay == ScheduleOverlay.None })
            assertEquals(0, goals.prepares)
        }
    }

    @Test
    fun `GIVEN the schedule WHEN a date is picked THEN the picker closes`() = runTest {
        schedule {
            awaitItem().eventSink(ScheduleEvent.OpenDatePicker)
            awaitUntil { it.overlay is ScheduleOverlay.DatePicker }.eventSink(ScheduleEvent.PickDate(tomorrow))

            awaitUntil { it.overlay == ScheduleOverlay.None }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN the week view WHEN next week is tapped THEN it asks to go a week ahead`() = runTest {
        schedule {
            awaitItem().eventSink(ScheduleEvent.NextWeek)

            val request = awaitUntil { it.scrollRequest != null }.scrollRequest
            assertEquals(Now.date().plus(7, DateTimeUnit.DAY), request?.date)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
