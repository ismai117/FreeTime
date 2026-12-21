package org.freetime

import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.screen.Screen
import kotlin.test.Test
import kotlin.test.assertNotNull
import org.freetime.core.screenkeys.OnboardingScreenKey
import org.freetime.core.screenkeys.ScheduleScreenKey
import org.freetime.core.screenkeys.SettingsScreenKey

// Runs on iOS only: the graph needs a platform context, and Android unit tests have no Context.
class AppGraphTest {
    private val circuit = createAppGraph().circuit

    private val screenKeys = listOf<Screen>(OnboardingScreenKey(), ScheduleScreenKey, SettingsScreenKey)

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
