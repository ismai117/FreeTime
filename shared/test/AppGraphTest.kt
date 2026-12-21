package org.freetime

import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.screen.Screen
import org.freetime.core.screenkeys.OnboardingScreenKey
import org.freetime.core.screenkeys.ScheduleScreenKey
import org.freetime.core.screenkeys.SettingsScreenKey
import kotlin.test.Test
import kotlin.test.assertNotNull

/** Checks that Metro wired every ui module's presenter and UI into the Circuit instance. */
class AppGraphTest {
    private val circuit = createAppGraph().circuit

    private val screenKeys = listOf<Screen>(OnboardingScreenKey, ScheduleScreenKey, SettingsScreenKey)

    @Test
    fun `every screen key has a presenter`() {
        screenKeys.forEach { key ->
            assertNotNull(circuit.presenter(key, Navigator.NoOp), "No presenter for $key")
        }
    }

    @Test
    fun `every screen key has a ui`() {
        screenKeys.forEach { key ->
            assertNotNull(circuit.ui(key), "No UI for $key")
        }
    }
}
