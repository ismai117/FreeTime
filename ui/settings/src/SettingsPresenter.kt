package org.freetime.ui.settings

import ai.model.ModelInfo
import ai.model.ModelProblem
import ai.model.ModelState
import ai.repository.AiSettingsRepository
import ai.repository.LocalModelRepository
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import appearance.model.ThemeMode
import appearance.repository.AppearanceRepository
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.runtime.Navigator
import dev.zacsweers.metro.AppScope
import org.freetime.core.screenkeys.OnboardingScreenKey
import org.freetime.core.screenkeys.SettingsScreenKey
import routine.model.Routine
import routine.model.clock
import routine.model.describeDays
import routine.repository.RoutineRepository

@CircuitInject(SettingsScreenKey::class, AppScope::class)
@Composable
fun SettingsPresenter(
    navigator: Navigator,
    routineRepository: RoutineRepository,
    appearanceRepository: AppearanceRepository,
    aiSettingsRepository: AiSettingsRepository,
    localModelRepository: LocalModelRepository,
): SettingsState {
    val routine = routineRepository.routine.collectAsState().value ?: Routine()
    val chosenTheme = appearanceRepository.themeMode.collectAsState().value ?: ThemeMode.SYSTEM
    val planForMe = aiSettingsRepository.planForMeEnabled.collectAsState().value ?: true
    val modelState = localModelRepository.state.collectAsState().value
    val systemDark = isSystemInDarkTheme()
    val rows = remember(routine) { settingsRows(routine) }

    return SettingsState(
        rows = rows,
        themeMode = if (chosenTheme ==
            ThemeMode.SYSTEM
        ) if (systemDark) ThemeMode.DARK else ThemeMode.LIGHT else {
            chosenTheme
        },
        planForMe = planForMe,
        aiModel = if (planForMe) aiModelUi(localModelRepository.model, modelState) else null,
    ) { event ->
        when (event) {
            is SettingsEvent.OpenSetupStep -> navigator.goTo(OnboardingScreenKey(event.step, fromSettings = true))

            is SettingsEvent.SetThemeMode -> appearanceRepository.setThemeMode(event.mode)

            is SettingsEvent.SetPlanForMe -> aiSettingsRepository.setPlanForMeEnabled(event.enabled)

            is SettingsEvent.AiModel -> when (event.action) {
                AiModelAction.DOWNLOAD, AiModelAction.CONTINUE, AiModelAction.TRY_AGAIN ->
                    localModelRepository.download()

                AiModelAction.CANCEL -> localModelRepository.cancelDownload()

                AiModelAction.REMOVE -> localModelRepository.remove()
            }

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
                "${clock(
                    work.start,
                )} to ${clock(work.end)}, ${describeDays(work.days)}"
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

internal fun aiModelUi(model: ModelInfo, state: ModelState): AiModelUi = when (state) {
    ModelState.Missing -> AiModelUi(
        status = "A ${gigabytes(model.sizeBytes)} AI model that runs on this phone, so it understands " +
            "what you type in your own words. Best on Wi-Fi.",
        action = AiModelAction.DOWNLOAD,
        progress = null,
    )

    is ModelState.Downloading -> {
        val fraction = if (state.totalBytes > 0) state.downloadedBytes.toFloat() / state.totalBytes else 0f
        AiModelUi(
            status = "Downloading… ${(fraction * 100).toInt()}% of ${gigabytes(state.totalBytes)}",
            action = AiModelAction.CANCEL,
            progress = fraction,
        )
    }

    is ModelState.Paused -> {
        val fraction = if (state.totalBytes > 0) state.downloadedBytes.toFloat() / state.totalBytes else 0f
        AiModelUi(
            status = "Download paused at ${(fraction * 100).toInt()}% of ${gigabytes(state.totalBytes)}",
            action = AiModelAction.CONTINUE,
            progress = fraction,
        )
    }

    ModelState.Available, ModelState.Loading, ModelState.Ready -> AiModelUi(
        status = "On this phone: ${model.name}, ${gigabytes(model.sizeBytes)}",
        action = AiModelAction.REMOVE,
        progress = null,
    )

    is ModelState.Failed -> when (state.problem) {
        ModelProblem.NOT_ENOUGH_SPACE -> AiModelUi(
            status = "Not enough space. It needs ${gigabytes(model.sizeBytes + SPACE_TO_SPARE)} free.",
            action = AiModelAction.TRY_AGAIN,
            progress = null,
        )

        ModelProblem.DOWNLOAD_FAILED -> AiModelUi(
            status = "The download stopped. Check your connection and try again.",
            action = AiModelAction.TRY_AGAIN,
            progress = null,
        )

        ModelProblem.CANT_LOAD -> AiModelUi(
            status = "The AI couldn't start on this phone. Remove it to free the space.",
            action = AiModelAction.REMOVE,
            progress = null,
        )
    }
}

internal fun gigabytes(bytes: Long): String {
    val tenths = ((bytes + 50_000_000) / 100_000_000).toInt()
    return "${tenths / 10}.${tenths % 10} GB"
}

// Matches the room data-ai leaves after a download.
private const val SPACE_TO_SPARE = 500L * 1024 * 1024
