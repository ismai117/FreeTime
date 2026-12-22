package org.freetime.ui.settings

import ai.model.ModelState
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.presenterTestOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest
import org.freetime.core.screenkeys.OnboardingScreenKey
import org.freetime.core.screenkeys.SettingsScreenKey
import org.freetime.testfixtures.FakeLocalModelRepository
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
    private val settings = FakeSettingsRepository(planForMeEnabled = true)
    private val model = FakeLocalModelRepository()

    @Test
    fun `GIVEN a saved routine WHEN Settings opens THEN each part of the routine is described`() = runTest {
        presenterTestOf({ SettingsPresenter(navigator, routines, settings, model) }) {
            val rows = awaitItem().rows

            assertEquals(listOf("Work", "Sleep", "Fixed routine", "Things you want to do"), rows.map { it.title })
            assertEquals("Gym, 07:00 to 08:30", rows[2].value)
            assertEquals("Muay Thai, Read", rows[3].value)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN Plan for me is on WHEN it is turned off THEN it is saved and the AI model row is hidden`() = runTest {
        presenterTestOf({ SettingsPresenter(navigator, routines, settings, model) }) {
            awaitUntil { it.planForMe }.eventSink(SettingsEvent.SetPlanForMe(false))

            assertNull(awaitUntil { !it.planForMe }.aiModel)
            assertEquals(false, settings.planForMeEnabled.value)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN the theme follows the phone WHEN Dark is chosen THEN dark is saved`() = runTest {
        presenterTestOf({ SettingsPresenter(navigator, routines, settings, model) }) {
            awaitUntil { it.themeMode == ThemeMode.SYSTEM }.eventSink(SettingsEvent.SetThemeMode(ThemeMode.DARK))

            awaitUntil { it.themeMode == ThemeMode.DARK }
            assertEquals(ThemeMode.DARK, settings.themeMode.value)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN the AI model isn't on the phone WHEN Download is tapped THEN it starts downloading`() = runTest {
        presenterTestOf({ SettingsPresenter(navigator, routines, settings, model) }) {
            awaitUntil { it.aiModel?.action == AiModelAction.DOWNLOAD }
                .eventSink(SettingsEvent.AiModel(AiModelAction.DOWNLOAD))

            awaitUntil { it.aiModel?.action == AiModelAction.CANCEL }
            assertEquals(1, model.downloads)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN the AI model is downloading WHEN Cancel is tapped THEN the download stops`() = runTest {
        model.stateFlow.value = ModelState.Downloading(1_000_000_000, 2_841_481_184)
        presenterTestOf({ SettingsPresenter(navigator, routines, settings, model) }) {
            awaitUntil { it.aiModel?.action == AiModelAction.CANCEL }
                .eventSink(SettingsEvent.AiModel(AiModelAction.CANCEL))

            awaitUntil { it.aiModel?.action == AiModelAction.DOWNLOAD }
            assertEquals(1, model.cancels)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN the AI model is on the phone WHEN Remove is tapped THEN it is removed`() = runTest {
        model.stateFlow.value = ModelState.Available
        presenterTestOf({ SettingsPresenter(navigator, routines, settings, model) }) {
            awaitUntil { it.aiModel?.action == AiModelAction.REMOVE }
                .eventSink(SettingsEvent.AiModel(AiModelAction.REMOVE))

            awaitUntil { it.aiModel?.action == AiModelAction.DOWNLOAD }
            assertEquals(1, model.removes)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN Settings is open WHEN a row is tapped THEN Onboarding opens at that step`() = runTest {
        presenterTestOf({ SettingsPresenter(navigator, routines, settings, model) }) {
            awaitItem().eventSink(SettingsEvent.OpenSetupStep(3))

            assertEquals(OnboardingScreenKey(3, fromSettings = true), navigator.awaitNextScreen())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN Settings is open WHEN Onboarding is tapped THEN Onboarding opens from the start`() = runTest {
        presenterTestOf({ SettingsPresenter(navigator, routines, settings, model) }) {
            awaitItem().eventSink(SettingsEvent.RestartSetup)

            assertEquals(OnboardingScreenKey(), navigator.awaitNextScreen())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN Settings is open WHEN back is tapped THEN Settings closes`() = runTest {
        presenterTestOf({ SettingsPresenter(navigator, routines, settings, model) }) {
            awaitItem().eventSink(SettingsEvent.NavigateBack)

            navigator.awaitPop()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN Settings on desktop WHEN a row is chosen THEN its step shows and closing it clears it`() = runTest {
        presenterTestOf({ SettingsPresenter(navigator, routines, settings, model) }) {
            awaitItem().eventSink(SettingsEvent.SelectStep(2))
            awaitUntil { it.selectedStep == 2 }.eventSink(SettingsEvent.SelectStep(null))

            awaitUntil { it.selectedStep == null }
            navigator.assertGoToIsEmpty()
            cancelAndIgnoreRemainingEvents()
        }
    }
}
