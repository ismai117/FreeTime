package org.freetime.ui.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.runtime.Navigator
import dev.zacsweers.metro.AppScope
import org.freetime.core.screenkeys.OnboardingScreenKey
import org.freetime.core.screenkeys.ScheduleScreenKey

@CircuitInject(OnboardingScreenKey::class, AppScope::class)
@Composable
fun OnboardingPresenter(
    navigator: Navigator,
): OnboardingState {
    val steps = OnboardingStep.entries

    var index by rememberSaveable { mutableIntStateOf(0) }

    return OnboardingState(
        step = steps[index],
        stepNumber = index + 1,
        stepCount = steps.size,
    ) { event ->
        when (event) {
            OnboardingEvent.Continue -> if (index < steps.lastIndex) {
                index++
            } else {
                navigator.resetRoot(ScheduleScreenKey)
            }

            OnboardingEvent.NavigateBack -> if (index > 0) {
                index--
            } else {
                navigator.pop()
            }
        }
    }
}
