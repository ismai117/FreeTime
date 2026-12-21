package org.freetime

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import appearance.model.ThemeMode
import appearance.repository.AppearanceRepository
import com.slack.circuit.foundation.Circuit
import dev.zacsweers.metro.Inject
import org.freetime.core.circuit.CircuitNavHost
import org.freetime.core.screenkeys.OnboardingScreenKey
import org.freetime.core.screenkeys.ScheduleScreenKey
import org.freetime.designsystem.DarkColors
import org.freetime.designsystem.FtTheme
import org.freetime.designsystem.LightColors
import org.jetbrains.compose.reload.DevelopmentEntryPoint
import routine.repository.RoutineRepository
import schedule.repository.PlanRepository

@Inject
class App(
    private val circuit: Circuit,
    private val appearanceRepository: AppearanceRepository,
    private val routineRepository: RoutineRepository,
    private val planRepository: PlanRepository,
) {
    @Composable
    @DevelopmentEntryPoint
    operator fun invoke() {
        val themeMode = appearanceRepository.themeMode.collectAsState().value
        val routine = routineRepository.routine.collectAsState().value
        val plans = planRepository.plans.collectAsState().value
        val systemDark = isSystemInDarkTheme()

        // Wait for the saved data so the first screen shows the user's real week.
        if (themeMode == null || routine == null || plans == null) {
            Box(Modifier.fillMaxSize().background(if (systemDark) DarkColors.background else LightColors.background))
            return
        }

        val dark = when (themeMode) {
            ThemeMode.SYSTEM -> systemDark
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        }
        val root = remember { if (routine.setupDone) ScheduleScreenKey else OnboardingScreenKey() }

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
