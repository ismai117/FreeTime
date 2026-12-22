package org.freetime.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldValue
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.foundation.CircuitContent
import dev.zacsweers.metro.AppScope
import org.freetime.core.screenkeys.OnboardingScreenKey
import org.freetime.core.screenkeys.SettingsScreenKey
import org.freetime.designsystem.FtIconButton
import org.freetime.designsystem.FtIcons
import org.freetime.designsystem.FtListRow
import org.freetime.designsystem.FtSegmentedControl
import org.freetime.designsystem.FtSwitch
import org.freetime.designsystem.FtText
import org.freetime.designsystem.FtTextButton
import org.freetime.designsystem.FtTheme
import org.freetime.designsystem.bleed
import org.freetime.ui.settings.components.AiModelRow
import settings.model.ThemeMode

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@CircuitInject(SettingsScreenKey::class, AppScope::class)
@Composable
fun SettingsScreen(
    modifier: Modifier,
    state: SettingsState,
) {
    val sink = state.eventSink

    // Esc closes the open step first (desktop), then leaves Settings.
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }
    val content = modifier
        .fillMaxSize()
        .background(FtTheme.colors.background)
        .focusRequester(focusRequester)
        .focusable()
        .onPreviewKeyEvent { event ->
            val escape = event.type == KeyEventType.KeyDown && event.key == Key.Escape
            if (escape) {
                sink(
                    if (state.selectedStep !=
                        null
                    ) {
                        SettingsEvent.SelectStep(null)
                    } else {
                        SettingsEvent.NavigateBack
                    },
                )
            }
            escape
        }

    // Phones and narrow windows show the list, and each part of the routine opens as its own screen.
    // Wide windows show the list with the chosen part beside it, so changing it never leaves Settings.
    val directive = calculatePaneScaffoldDirective(currentWindowAdaptiveInfoV2())
    if (directive.maxHorizontalPartitions < 2) {
        Box(content, contentAlignment = Alignment.TopCenter) {
            SettingsList(
                state = state,
                onOpenStep = { sink(SettingsEvent.OpenSetupStep(it)) },
                modifier = Modifier.widthIn(max = MAX_CONTENT_WIDTH).fillMaxSize(),
            )
        }
        return
    }

    ListDetailPaneScaffold(
        directive = directive,
        value = ThreePaneScaffoldValue(
            primary = PaneAdaptedValue.Expanded,
            secondary = PaneAdaptedValue.Expanded,
            tertiary = PaneAdaptedValue.Hidden,
        ),
        listPane = {
            AnimatedPane {
                SettingsList(state = state, onOpenStep = {
                    sink(SettingsEvent.SelectStep(it))
                }, modifier = Modifier.fillMaxSize())
            }
        },
        detailPane = {
            AnimatedPane { StepPane(state.selectedStep, sink) }
        },
        modifier = content,
    )
}

// The setup step being changed, shown with the same screen setup uses. Saving or going back closes it.
@Composable
private fun StepPane(step: Int?, sink: (SettingsEvent) -> Unit) {
    val colors = FtTheme.colors
    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind { drawLine(colors.line, Offset(0f, 0f), Offset(0f, size.height), strokeWidth = 1.dp.toPx()) },
        contentAlignment = Alignment.Center,
    ) {
        if (step == null) {
            FtText("Choose something on the left to change it.", color = colors.muted)
        } else {
            CircuitContent(
                screen = OnboardingScreenKey(step, fromSettings = true),
                modifier = Modifier.fillMaxSize(),
                onNavEvent = { sink(SettingsEvent.SelectStep(null)) },
                key = step,
            )
        }
    }
}

@Composable
private fun SettingsList(
    state: SettingsState,
    onOpenStep: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sink = state.eventSink
    val colors = FtTheme.colors
    Column(
        modifier = modifier
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.bleed(start = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FtIconButton(FtIcons.ArrowBack, "Back to schedule", onClick = { sink(SettingsEvent.NavigateBack) })
            FtText(
                text = "Settings",
                style = FtTheme.typography.title,
                modifier = Modifier.semantics { heading() },
            )
        }

        Column(Modifier.padding(top = 8.dp)) {
            state.rows.forEach { row ->
                FtListRow(
                    title = row.title,
                    subtitle = row.value,
                    onClick = { onOpenStep(row.step) },
                    modifier = if (row.step == state.selectedStep) {
                        Modifier.background(colors.track, RoundedCornerShape(12.dp)).padding(horizontal = 12.dp)
                    } else {
                        Modifier
                    },
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 76.dp)
                    .drawBehind {
                        val y = size.height - 0.5.dp.toPx()
                        drawLine(colors.line, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
                    },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FtText("Appearance")
                FtSegmentedControl(
                    options = listOf("Light", "Dark"),
                    selectedIndex = if (state.showsDark()) 1 else 0,
                    onSelect = { sink(SettingsEvent.SetThemeMode(if (it == 1) ThemeMode.DARK else ThemeMode.LIGHT)) },
                    segmentWidth = 72.dp,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 76.dp)
                    .pointerHoverIcon(PointerIcon.Hand)
                    .toggleable(
                        value = state.planForMe,
                        role = Role.Switch,
                        interactionSource = null,
                        indication = null,
                        onValueChange = { sink(SettingsEvent.SetPlanForMe(it)) },
                    )
                    .drawBehind {
                        val y = size.height - 0.5.dp.toPx()
                        drawLine(colors.line, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
                    },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f).padding(end = 16.dp)) {
                    FtText("Plan for me")
                    FtText(
                        text = "Suggests free times for what you want to do",
                        style = FtTheme.typography.label,
                        color = colors.muted,
                    )
                }
                FtSwitch(checked = state.planForMe)
            }

            state.aiModel?.let { model ->
                AiModelRow(model, onAction = { sink(SettingsEvent.AiModel(it)) })
            }

            FtTextButton(
                text = "Onboarding",
                onClick = { sink(SettingsEvent.RestartSetup) },
                height = 60.dp,
            )
        }
    }
}

private val MAX_CONTENT_WIDTH = 600.dp

@Composable
private fun SettingsState.showsDark(): Boolean = when (themeMode) {
    ThemeMode.DARK -> true
    ThemeMode.LIGHT -> false
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
}
