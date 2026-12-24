package org.freetime.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.runtime.Navigator
import dev.zacsweers.metro.AppScope
import org.freetime.core.screenkeys.OnboardingScreenKey
import org.freetime.core.screenkeys.SettingsScreenKey
import routine.model.Routine
import routine.model.clock
import routine.model.describeDays
import routine.repository.RoutineRepository
import settings.model.ThemeMode
import settings.repository.SettingsRepository

@CircuitInject(SettingsScreenKey::class, AppScope::class)
@Composable
fun SettingsPresenter(
    navigator: Navigator,
    routineRepository: RoutineRepository,
    settingsRepository: SettingsRepository,
): SettingsState {
    val routine = routineRepository.routine.collectAsState().value ?: Routine()
    val chosenTheme = settingsRepository.themeMode.collectAsState().value ?: ThemeMode.SYSTEM
    val rows = remember(routine) { settingsRows(routine) }

    return SettingsState(
        rows = rows,
        themeMode = chosenTheme,
    ) { event ->
        when (event) {
            is SettingsEvent.OpenSetupStep -> navigator.goTo(OnboardingScreenKey(event.step, fromSettings = true))
            is SettingsEvent.SetThemeMode -> settingsRepository.setThemeMode(event.mode)
            SettingsEvent.RestartSetup -> navigator.goTo(OnboardingScreenKey())
            SettingsEvent.NavigateBack -> navigator.pop()
        }
    }
}

private fun settingsRows(routine: Routine): List<SettingsRow> {
    val work = routine.work
    return listOf(
        SettingsRow(
            title = "Work",
            value = if (work.days.isEmpty()) {
                "Not set"
            } else {
                "${clock(work.start)} to ${clock(work.end)}, ${describeDays(work.days)}"
            },
            step = 1,
        ),
        SettingsRow("Sleep", "${clock(routine.bedtime)} to ${clock(routine.wake)}", step = 2),
        SettingsRow(
            title = "Fixed routine",
            value = routine.fixed.joinToString("; ") {
                "${it.name}, ${clock(it.start)} to ${clock(it.end)}"
            }.ifEmpty { "Nothing yet" },
            step = 3,
        ),
        SettingsRow("Things you want to do", routine.ideas.joinToString(", ").ifEmpty { "Nothing yet" }, step = 4),
    )
}
