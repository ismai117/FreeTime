package org.freetime

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import appearance.model.ThemeMode
import appearance.repository.AppearanceRepository
import com.slack.circuit.foundation.Circuit
import dev.zacsweers.metro.Inject
import org.freetime.core.circuit.CircuitNavHost
import org.freetime.core.screenkeys.OnboardingScreenKey
import org.freetime.core.screenkeys.ScheduleScreenKey
import org.freetime.designsystem.FtTheme
import org.jetbrains.compose.reload.DevelopmentEntryPoint
import routine.repository.RoutineRepository

@Inject
class App(
    private val circuit: Circuit,
    private val appearanceRepository: AppearanceRepository,
    private val routineRepository: RoutineRepository,
) {
    @Composable
    @DevelopmentEntryPoint
    operator fun invoke() {
        val themeMode by appearanceRepository.themeMode.collectAsState()
        val dark = themeMode?.let { it == ThemeMode.DARK } ?: isSystemInDarkTheme()
        val root = remember { if (routineRepository.routine.value.setupDone) ScheduleScreenKey else OnboardingScreenKey() }

        FtTheme(dark = dark) {
            Box(Modifier.fillMaxSize().background(FtTheme.colors.background)) {
                CircuitNavHost(
                    circuit = circuit,
                    root = root,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}
