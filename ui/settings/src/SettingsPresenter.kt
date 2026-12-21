package org.freetime.ui.settings

import androidx.compose.runtime.Composable
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.runtime.Navigator
import dev.zacsweers.metro.AppScope
import org.freetime.core.screenkeys.OnboardingScreenKey
import org.freetime.core.screenkeys.SettingsScreenKey

@CircuitInject(SettingsScreenKey::class, AppScope::class)
@Composable
fun SettingsPresenter(
    navigator: Navigator,
): SettingsState {
    return SettingsState { event ->
        when (event) {
            SettingsEvent.RestartSetup -> navigator.goTo(OnboardingScreenKey)

            SettingsEvent.NavigateBack -> navigator.pop()
        }
    }
}
