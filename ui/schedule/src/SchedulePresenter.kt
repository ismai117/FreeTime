package org.freetime.ui.schedule

import androidx.compose.runtime.Composable
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.runtime.Navigator
import dev.zacsweers.metro.AppScope
import org.freetime.core.screenkeys.ScheduleScreenKey
import org.freetime.core.screenkeys.SettingsScreenKey

@CircuitInject(ScheduleScreenKey::class, AppScope::class)
@Composable
fun SchedulePresenter(
    navigator: Navigator,
): ScheduleState {
    return ScheduleState { event ->
        when (event) {
            ScheduleEvent.OpenSettings -> navigator.goTo(SettingsScreenKey)
        }
    }
}
