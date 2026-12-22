package org.freetime.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.layout.SupportingPaneScaffold
import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldValue
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.slack.circuit.codegen.annotations.CircuitInject
import dev.zacsweers.metro.AppScope
import org.freetime.core.screenkeys.OnboardingScreenKey
import org.freetime.designsystem.FtChip
import org.freetime.designsystem.FtChipRow
import org.freetime.designsystem.FtIconButton
import org.freetime.designsystem.FtIcons
import org.freetime.designsystem.FtListRow
import org.freetime.designsystem.FtPrimaryButton
import org.freetime.designsystem.FtSegmentedControl
import org.freetime.designsystem.FtText
import org.freetime.designsystem.FtTheme
import org.freetime.designsystem.FtTimeRangePicker
import org.freetime.designsystem.bleed
import org.freetime.ui.onboarding.components.AddOwnField
import org.freetime.ui.onboarding.components.DayPreview
import org.freetime.ui.onboarding.components.DaySelector
import org.freetime.ui.onboarding.components.FixedItemSheet
import org.freetime.ui.onboarding.components.FreeDayBar

private val GET_READY_OPTIONS = listOf(0 to "None", 30 to "30 min", 60 to "1 h", 90 to "1.5 h")

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@CircuitInject(OnboardingScreenKey::class, AppScope::class)
@Composable
fun OnboardingScreen(
    modifier: Modifier,
    state: OnboardingState,
) {
    val sink = state.eventSink
    val colors = FtTheme.colors

    // Phones and narrow windows show one step at a time. Wide windows show a live preview of the day
    // beside the step, so each answer shows straight away how much time is left.
    val directive = calculatePaneScaffoldDirective(currentWindowAdaptiveInfoV2())
    Box(modifier = modifier.fillMaxSize().background(colors.background)) {
        if (directive.maxHorizontalPartitions < 2) {
            OnboardingQuestion(
                state = state,
                showDayBar = state.step == OnboardingStep.IDEAS,
                modifier = Modifier.widthIn(max = MAX_CONTENT_WIDTH).fillMaxSize().align(Alignment.TopCenter),
            )
        } else {
            SupportingPaneScaffold(
                directive = directive,
                value = ThreePaneScaffoldValue(
                    primary = PaneAdaptedValue.Expanded,
                    secondary = PaneAdaptedValue.Expanded,
                    tertiary = PaneAdaptedValue.Hidden,
                ),
                mainPane = {
                    AnimatedPane {
                        Box(Modifier.fillMaxSize()) {
                            OnboardingQuestion(
                                state = state,
                                showDayBar = false,
                                modifier = Modifier.widthIn(
                                    max = MAX_CONTENT_WIDTH,
                                ).fillMaxSize().align(Alignment.TopCenter),
                            )
                        }
                    }
                },
                supportingPane = {
                    AnimatedPane { state.freeDay?.let { DayPreview(it) } }
                },
            )
        }

        state.fixedSheet?.let { FixedItemSheet(it, sink) }
    }
}

// The question, the answers and the button to move on.
@Composable
private fun OnboardingQuestion(
    state: OnboardingState,
    showDayBar: Boolean,
    modifier: Modifier = Modifier,
) {
    val sink = state.eventSink
    val colors = FtTheme.colors
    Column(modifier.safeDrawingPadding()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 20.dp, top = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FtIconButton(FtIcons.ArrowBack, "Back", onClick = { sink(OnboardingEvent.NavigateBack) })
            FtText(state.stepLabel, style = FtTheme.typography.label, color = colors.muted)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            FtText(
                text = state.step.question,
                style = FtTheme.typography.display,
                modifier = Modifier.semantics { heading() },
            )

            state.times?.let { times ->
                FtTimeRangePicker(
                    startLabel = times.startLabel,
                    endLabel = times.endLabel,
                    start = times.start,
                    end = times.end,
                    active = times.active,
                    onFieldClick = { sink(OnboardingEvent.SelectTimeField(it)) },
                    onTimeChange = { field, minutes -> sink(OnboardingEvent.ChangeTime(field, minutes)) },
                    large = true,
                )
            }

            when (state.step) {
                OnboardingStep.WORK -> DaySelector(
                    selected = state.workDays,
                    onToggle = { sink(OnboardingEvent.ToggleWorkDay(it)) },
                )

                OnboardingStep.SLEEP -> state.getReady?.let { getReady ->
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        FtText("Time to get ready")
                        FtSegmentedControl(
                            options = GET_READY_OPTIONS.map { it.second },
                            selectedIndex = GET_READY_OPTIONS.indexOfFirst { it.first == getReady },
                            onSelect = { sink(OnboardingEvent.SetGetReady(GET_READY_OPTIONS[it].first)) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                OnboardingStep.FIXED_ROUTINE -> {
                    Column(Modifier.bleed(top = 8.dp)) {
                        state.fixedItems.forEach { item ->
                            FtListRow(
                                title = item.name,
                                subtitle = item.summary,
                                onClick = { sink(OnboardingEvent.OpenFixedItem(item.id)) },
                                titleStyle = FtTheme.typography.bodyMedium,
                                showChevron = true,
                            )
                        }
                    }
                    ChipsAndOwn(state)
                }

                OnboardingStep.IDEAS -> ChipsAndOwn(state)
            }
        }

        Column(
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (showDayBar) state.freeDay?.let { FreeDayBar(it) }
            FtPrimaryButton(
                text = state.continueLabel,
                onClick = { sink(OnboardingEvent.Continue) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun ChipsAndOwn(state: OnboardingState) {
    val sink = state.eventSink
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FtChipRow {
            state.chips.forEach { chip ->
                FtChip(
                    text = chip.label,
                    selected = chip.selected,
                    onClick = { sink(OnboardingEvent.PickChip(chip.label)) },
                )
            }
        }
        AddOwnField(
            value = state.ownText,
            onValueChange = { sink(OnboardingEvent.OwnTextChanged(it)) },
            onAdd = { sink(OnboardingEvent.AddOwn) },
        )
    }
}

private val MAX_CONTENT_WIDTH = 600.dp
