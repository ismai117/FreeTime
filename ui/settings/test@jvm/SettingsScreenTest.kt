package org.freetime.ui.settings

import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import com.slack.circuit.test.TestEventSink
import kotlin.test.Test
import org.freetime.designsystem.FtTheme
import settings.model.ThemeMode

@OptIn(ExperimentalTestApi::class)
// The phone layout: a phone-sized window.
class SettingsScreenTest {
    private val events = TestEventSink<SettingsEvent>()

    private fun state(
        planForMe: Boolean = true,
        aiModel: AiModelUi = AiModelUi("A 2.8 GB AI model that runs on this phone.", AiModelAction.DOWNLOAD, null),
    ) = SettingsState(
        rows = listOf(
            SettingsRow("Work", "09:00 to 17:00, Mon to Fri", step = 1),
            SettingsRow("Sleep", "22:00 to 06:00", step = 2),
        ),
        themeMode = ThemeMode.LIGHT,
        planForMe = planForMe,
        aiModel = if (planForMe) aiModel else null,
        selectedStep = null,
        eventSink = events,
    )

    @Test
    fun `GIVEN a routine WHEN Settings shows THEN each row shows its value`() = runDesktopComposeUiTest(width = 400, height = 860) {
        setContent { FtTheme(dark = false) { SettingsScreen(Modifier, state()) } }

        onNodeWithText("09:00 to 17:00, Mon to Fri").assertIsDisplayed()
        onNodeWithText("22:00 to 06:00").assertIsDisplayed()
    }

    @Test
    fun `GIVEN Settings WHEN a row is tapped THEN it asks to open that step`() = runDesktopComposeUiTest(width = 400, height = 860) {
        setContent { FtTheme(dark = false) { SettingsScreen(Modifier, state()) } }

        onNodeWithText("Sleep").performClick()

        events.assertEvent(SettingsEvent.OpenSetupStep(2))
    }

    @Test
    fun `GIVEN Plan for me is on WHEN its row is tapped THEN it asks to turn it off`() = runDesktopComposeUiTest(width = 400, height = 860) {
        setContent { FtTheme(dark = false) { SettingsScreen(Modifier, state(planForMe = true)) } }

        onNodeWithText("Plan for me").performClick()

        events.assertEvent(SettingsEvent.SetPlanForMe(false))
    }

    @Test
    fun `GIVEN Plan for me is off WHEN Settings shows THEN the AI model row is hidden`() = runDesktopComposeUiTest(width = 400, height = 860) {
        setContent { FtTheme(dark = false) { SettingsScreen(Modifier, state(planForMe = false)) } }

        onNodeWithText("AI model").assertDoesNotExist()
    }

    @Test
    fun `GIVEN the AI model isn't on the phone WHEN Download is tapped THEN it asks to download`() = runDesktopComposeUiTest(width = 400, height = 860) {
        setContent { FtTheme(dark = false) { SettingsScreen(Modifier, state()) } }

        onNodeWithText("Download").performClick()

        events.assertEvent(SettingsEvent.AiModel(AiModelAction.DOWNLOAD))
    }

    @Test
    fun `GIVEN the AI model is downloading WHEN Cancel is tapped THEN it asks to cancel`() = runDesktopComposeUiTest(width = 400, height = 860) {
        val downloading = AiModelUi("Downloading… 45% of 2.8 GB", AiModelAction.CANCEL, 0.45f)
        setContent { FtTheme(dark = false) { SettingsScreen(Modifier, state(aiModel = downloading)) } }

        onNodeWithText("Downloading… 45% of 2.8 GB").assertIsDisplayed()
        onNodeWithText("Cancel").performClick()

        events.assertEvent(SettingsEvent.AiModel(AiModelAction.CANCEL))
    }

    @Test
    fun `GIVEN the light theme WHEN Dark is tapped THEN it asks for the dark theme`() = runDesktopComposeUiTest(width = 400, height = 860) {
        setContent { FtTheme(dark = false) { SettingsScreen(Modifier, state()) } }

        onNodeWithText("Dark").performClick()

        events.assertEvent(SettingsEvent.SetThemeMode(ThemeMode.DARK))
    }

    @Test
    fun `GIVEN Settings WHEN Onboarding is tapped THEN it asks to restart setup`() = runDesktopComposeUiTest(width = 400, height = 860) {
        setContent { FtTheme(dark = false) { SettingsScreen(Modifier, state()) } }

        onNodeWithText("Onboarding").performClick()

        events.assertEvent(SettingsEvent.RestartSetup)
    }

    @Test
    fun `GIVEN Settings WHEN back is tapped THEN it asks to go back`() = runDesktopComposeUiTest(width = 400, height = 860) {
        setContent { FtTheme(dark = false) { SettingsScreen(Modifier, state()) } }

        onNodeWithContentDescription("Back to schedule").performClick()

        events.assertEvent(SettingsEvent.NavigateBack)
    }

    @Test
    fun `GIVEN Settings WHEN Escape is pressed THEN it asks to go back`() = runDesktopComposeUiTest(width = 400, height = 860) {
        setContent { FtTheme(dark = false) { SettingsScreen(Modifier, state()) } }

        onRoot().performKeyInput { pressKey(Key.Escape) }

        events.assertEvent(SettingsEvent.NavigateBack)
    }
}
