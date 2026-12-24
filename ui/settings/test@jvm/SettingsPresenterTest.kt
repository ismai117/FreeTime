package org.freetime.ui.settings

import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.presenterTestOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest
import org.freetime.core.screenkeys.OnboardingScreenKey
import org.freetime.core.screenkeys.SettingsScreenKey
import org.freetime.testfixtures.FakeRoutineRepository
import org.freetime.testfixtures.FakeSettingsRepository
import org.freetime.testfixtures.awaitUntil
import routine.model.FixedItem
import routine.model.Routine
import routine.model.WEEKDAYS
import settings.model.ThemeMode

class SettingsPresenterTest {
    private val navigator = FakeNavigator(SettingsScreenKey)
    private val routines = FakeRoutineRepository(
        Routine(
            fixed = listOf(FixedItem(id = 1, name = "Gym", start = 7 * 60, duration = 90, days = WEEKDAYS)),
            ideas = listOf("Muay Thai", "Read"),
            setupDone = true,
        ),
    )
    private val settings = FakeSettingsRepository()

    @Test
    fun `GIVEN a saved routine WHEN Settings opens THEN each part of the routine is described`() = runTest {
        presenterTestOf({ SettingsPresenter(navigator, routines, settings) }) {
            val rows = awaitItem().rows

            assertEquals(listOf("Work", "Sleep", "Fixed routine", "Things you want to do"), rows.map { it.title })
            assertEquals("Gym, 07:00 to 08:30", rows[2].value)
            assertEquals("Muay Thai, Read", rows[3].value)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN the theme follows the phone WHEN Dark is chosen THEN dark is saved`() = runTest {
        presenterTestOf({ SettingsPresenter(navigator, routines, settings) }) {
            awaitUntil { it.themeMode == ThemeMode.SYSTEM }.eventSink(SettingsEvent.SetThemeMode(ThemeMode.DARK))

            awaitUntil { it.themeMode == ThemeMode.DARK }
            assertEquals(ThemeMode.DARK, settings.themeMode.value)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN Settings is open WHEN a row is tapped THEN Onboarding opens at that step`() = runTest {
        presenterTestOf({ SettingsPresenter(navigator, routines, settings) }) {
            awaitItem().eventSink(SettingsEvent.OpenSetupStep(3))

            assertEquals(OnboardingScreenKey(3, fromSettings = true), navigator.awaitNextScreen())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN Settings is open WHEN Onboarding is tapped THEN Onboarding opens from the start`() = runTest {
        presenterTestOf({ SettingsPresenter(navigator, routines, settings) }) {
            awaitItem().eventSink(SettingsEvent.RestartSetup)

            assertEquals(OnboardingScreenKey(), navigator.awaitNextScreen())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN Settings is open WHEN back is tapped THEN Settings closes`() = runTest {
        presenterTestOf({ SettingsPresenter(navigator, routines, settings) }) {
            awaitItem().eventSink(SettingsEvent.NavigateBack)

            navigator.awaitPop()
            cancelAndIgnoreRemainingEvents()
        }
    }
}
