package org.freetime.ui.settings

import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import com.slack.circuit.test.TestEventSink
import kotlin.test.Test
import org.freetime.designsystem.FtTheme
import settings.model.ThemeMode

// The desktop layout: the list, with the chosen part of the routine beside it.
@OptIn(ExperimentalTestApi::class)
class SettingsDesktopTest {
    private val events = TestEventSink<SettingsEvent>()

    private val state = SettingsState(
        rows = listOf(
            SettingsRow("Work", "09:00 to 17:00, Mon to Fri", step = 1),
            SettingsRow("Sleep", "22:00 to 06:00", step = 2),
        ),
        themeMode = ThemeMode.LIGHT,
        planForMe = true,
        aiModel = null,
        selectedStep = null,
        eventSink = events,
    )

    @Test
    fun `GIVEN nothing is chosen WHEN Settings shows on desktop THEN it says to choose something`() =
        runDesktopComposeUiTest(width = 1280, height = 800) {
            setContent { FtTheme(dark = false) { SettingsScreen(Modifier, state) } }

            onNodeWithText("Choose something on the left to change it.").assertIsDisplayed()
        }

    @Test
    fun `GIVEN Settings on desktop WHEN a row is tapped THEN it asks to show that step beside the list`() =
        runDesktopComposeUiTest(width = 1280, height = 800) {
            setContent { FtTheme(dark = false) { SettingsScreen(Modifier, state) } }

            onNodeWithText("Sleep").performClick()

            events.assertEvent(SettingsEvent.SelectStep(2))
        }
}
