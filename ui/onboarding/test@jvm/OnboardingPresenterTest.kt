package org.freetime.ui.onboarding

import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.presenterTestOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest
import org.freetime.core.screenkeys.OnboardingScreenKey
import org.freetime.core.screenkeys.ScheduleScreenKey
import org.freetime.core.testing.FakeRoutineRepository
import org.freetime.core.testing.awaitUntil
import org.freetime.designsystem.TimeField
import routine.model.Routine
import routine.model.WEEKDAYS

class OnboardingPresenterTest {
    private val routines = FakeRoutineRepository(Routine())

    private fun step(number: Int, fromSettings: Boolean = false) = OnboardingScreenKey(number, fromSettings)

    @Test
    fun `GIVEN setup from the start WHEN the first step opens THEN it asks about work`() = runTest {
        val navigator = FakeNavigator(step(1))
        presenterTestOf({ OnboardingPresenter(step(1), navigator, routines) }) {
            val state = awaitItem()

            assertEquals(OnboardingStep.WORK, state.step)
            assertEquals("1 of 4", state.stepLabel)
            assertEquals("Continue", state.continueLabel)
            assertEquals(9 * 60, state.times?.start)
            assertEquals(17 * 60, state.times?.end)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN the work step WHEN Continue is tapped THEN the sleep step opens`() = runTest {
        val navigator = FakeNavigator(step(1))
        presenterTestOf({ OnboardingPresenter(step(1), navigator, routines) }) {
            awaitItem().eventSink(OnboardingEvent.Continue)

            assertEquals(step(2), navigator.awaitNextScreen())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN work starts at 9am WHEN the start is changed to 8am THEN it is saved`() = runTest {
        val navigator = FakeNavigator(step(1))
        presenterTestOf({ OnboardingPresenter(step(1), navigator, routines) }) {
            awaitItem().eventSink(OnboardingEvent.ChangeTime(TimeField.Start, 8 * 60))

            assertEquals(8 * 60, awaitUntil { it.times?.start == 8 * 60 }.times?.start)
            assertEquals(8 * 60, routines.routine.value?.work?.start)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN Monday is a workday WHEN Monday is tapped THEN it is no longer a workday`() = runTest {
        val navigator = FakeNavigator(step(1))
        presenterTestOf({ OnboardingPresenter(step(1), navigator, routines) }) {
            awaitUntil { 0 in it.workDays }.eventSink(OnboardingEvent.ToggleWorkDay(0))

            awaitUntil { 0 !in it.workDays }
            assertEquals(WEEKDAYS - 0, routines.routine.value?.work?.days)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN the fixed routine step WHEN Commute is picked THEN it is added for weekday mornings and opened`() =
        runTest {
            val navigator = FakeNavigator(step(3))
            presenterTestOf({ OnboardingPresenter(step(3), navigator, routines) }) {
                awaitUntil { state -> state.chips.any { it.label == "Commute" } }
                    .eventSink(OnboardingEvent.PickChip("Commute"))

                val state = awaitUntil { it.fixedSheet != null }
                assertEquals("Commute", state.fixedSheet?.name)
                assertEquals(8 * 60 + 30, state.fixedSheet?.times?.start)
                assertEquals(9 * 60, state.fixedSheet?.times?.end)
                assertEquals(WEEKDAYS, state.fixedSheet?.days)
                assertTrue(state.chips.none { it.label == "Commute" })
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `GIVEN a fixed item is open WHEN Remove is tapped THEN it is removed and closed`() = runTest {
        val navigator = FakeNavigator(step(3))
        presenterTestOf({ OnboardingPresenter(step(3), navigator, routines) }) {
            val listed = awaitUntil { state -> state.fixedItems.any { it.name == "Gym" } }
            listed.eventSink(OnboardingEvent.OpenFixedItem(listed.fixedItems.first { it.name == "Gym" }.id))
            awaitUntil { it.fixedSheet?.name == "Gym" }.eventSink(OnboardingEvent.RemoveFixedItem)

            val state = awaitUntil { it.fixedSheet == null && it.fixedItems.none { item -> item.name == "Gym" } }
            assertNull(state.fixedSheet)
            assertTrue(routines.routine.value?.fixed.orEmpty().none { it.name == "Gym" })
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN the ideas step WHEN Cook is tapped THEN it is chosen`() = runTest {
        val navigator = FakeNavigator(step(4))
        presenterTestOf({ OnboardingPresenter(step(4), navigator, routines) }) {
            awaitUntil { state -> state.chips.any { it.label == "Cook" && !it.selected } }
                .eventSink(OnboardingEvent.PickChip("Cook"))

            awaitUntil { state -> state.chips.any { it.label == "Cook" && it.selected } }
            assertTrue("Cook" in routines.routine.value?.ideas.orEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN the ideas step WHEN an idea of my own is added THEN it is chosen and the field is cleared`() = runTest {
        val navigator = FakeNavigator(step(4))
        presenterTestOf({ OnboardingPresenter(step(4), navigator, routines) }) {
            awaitItem().eventSink(OnboardingEvent.OwnTextChanged("  Calligraphy "))
            awaitUntil { it.ownText.isNotEmpty() }.eventSink(OnboardingEvent.AddOwn)

            val state = awaitUntil { s -> s.ownText.isEmpty() && s.chips.any { it.label == "Calligraphy" } }
            assertEquals(true, state.chips.first { it.label == "Calligraphy" }.selected)
            assertEquals("", state.ownText)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN the last step WHEN See my schedule is tapped THEN setup is done and the schedule opens`() = runTest {
        val navigator = FakeNavigator(step(4))
        presenterTestOf({ OnboardingPresenter(step(4), navigator, routines) }) {
            val state = awaitItem()
            assertEquals("See my schedule", state.continueLabel)
            state.eventSink(OnboardingEvent.Continue)

            assertEquals(ScheduleScreenKey, navigator.awaitResetRoot().newRoot)
            assertEquals(true, routines.routine.value?.setupDone)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN a step opened from Settings WHEN Save is tapped THEN it goes back to Settings`() = runTest {
        val navigator = FakeNavigator(step(2, fromSettings = true))
        presenterTestOf({ OnboardingPresenter(step(2, fromSettings = true), navigator, routines) }) {
            val state = awaitItem()
            assertEquals("Settings", state.stepLabel)
            assertEquals("Save", state.continueLabel)
            state.eventSink(OnboardingEvent.Continue)

            navigator.awaitPop()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN the first screen of the app WHEN back is tapped THEN the schedule becomes the first screen`() = runTest {
        val navigator = FakeNavigator(step(1))
        presenterTestOf({ OnboardingPresenter(step(1), navigator, routines) }) {
            awaitItem().eventSink(OnboardingEvent.NavigateBack)

            assertEquals(ScheduleScreenKey, navigator.awaitResetRoot().newRoot)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
