package org.freetime

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.slack.circuit.foundation.Circuit
import dev.zacsweers.metro.Inject
import org.freetime.core.circuit.CircuitNavHost
import org.freetime.core.screenkeys.OnboardingScreenKey
import org.jetbrains.compose.reload.DevelopmentEntryPoint

@Inject
class App(
    private val circuit: Circuit,
) {
    @Composable
    @DevelopmentEntryPoint
    operator fun invoke() {
        MaterialTheme {
            Surface(Modifier.fillMaxSize()) {
                CircuitNavHost(
                    circuit = circuit,
                    root = OnboardingScreenKey,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}
