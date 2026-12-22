package org.freetime.ui.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.compose.material3.adaptive.layout.SupportingPaneScaffold
import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldValue
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.slack.circuit.codegen.annotations.CircuitInject
import dev.zacsweers.metro.AppScope
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.datetime.daysUntil
import org.freetime.core.screenkeys.ScheduleScreenKey
import org.freetime.designsystem.FtScrim
import org.freetime.designsystem.FtTheme
import org.freetime.ui.schedule.components.Agenda
import org.freetime.ui.schedule.components.AskBar
import org.freetime.ui.schedule.components.BottomFade
import org.freetime.ui.schedule.components.DatePickerCard
import org.freetime.ui.schedule.components.GoalSheet
import org.freetime.ui.schedule.components.GoalSheetContent
import org.freetime.ui.schedule.components.MoveCard
import org.freetime.ui.schedule.components.PlanForMePrompt
import org.freetime.ui.schedule.components.PlanSheet
import org.freetime.ui.schedule.components.PlanSheetContent
import org.freetime.ui.schedule.components.ReviewCard
import org.freetime.ui.schedule.components.ScheduleHeader
import org.freetime.ui.schedule.components.SidePanel
import org.freetime.ui.schedule.components.WeekView
import org.freetime.ui.schedule.components.weekStartOf
import org.freetime.ui.schedule.components.weekTitle

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@CircuitInject(ScheduleScreenKey::class, AppScope::class)
@Composable
fun ScheduleScreen(
    modifier: Modifier,
    state: ScheduleState,
) {
    val sink by rememberUpdatedState(state.eventSink)

    // Phones and narrow windows have room for one pane and show the day-by-day list. Wide windows
    // (desktop, tablets in landscape) show the whole week, with a panel beside it.
    val directive = calculatePaneScaffoldDirective(currentWindowAdaptiveInfoV2())
    val desktop = directive.maxHorizontalPartitions >= 2

    // Keyboard shortcuts work whenever the schedule has focus, so it takes focus back when a sheet closes.
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(state.overlay == ScheduleOverlay.None) { focusRequester.requestFocus() }
    val shortcuts = Modifier
        .focusRequester(focusRequester)
        .focusable()
        .onPreviewKeyEvent { event -> shortcut(event, state.overlay, state.planForMe, desktop)?.also(sink) != null }

    val content = modifier.fillMaxSize().background(FtTheme.colors.background).then(shortcuts)
    if (desktop) DesktopSchedule(state, sink, directive, content) else PhoneSchedule(state, sink, content)
}

// The day-by-day list, with plans and Plan for me opening from the bottom.
@Composable
private fun PhoneSchedule(
    state: ScheduleState,
    sink: (ScheduleEvent) -> Unit,
    modifier: Modifier,
) {
    val agenda = state.agenda
    val overlay = state.overlay
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = agenda.firstDate.daysUntil(agenda.today))
    val topLinePx = with(LocalDensity.current) { 24.dp.toPx() }

    LaunchedEffect(state.scrollRequest) {
        val request = state.scrollRequest ?: return@LaunchedEffect
        val index = agenda.firstDate.daysUntil(request.date)
        if (request.animate) listState.animateScrollToItem(index) else listState.scrollToItem(index)
        sink(ScheduleEvent.ScrollSettled)
    }
    LaunchedEffect(listState, agenda.firstDate) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull { it.offset <= topLinePx }?.index
                ?: listState.firstVisibleItemIndex
        }
            .distinctUntilChanged()
            .collect { sink(ScheduleEvent.VisibleDateChanged(agenda.dateAt(it))) }
    }

    Box(modifier) {
        Column(Modifier.fillMaxSize()) {
            ScheduleHeader(state.monthTitle, sink, Modifier.statusBarsPadding())
            Agenda(
                agenda = agenda,
                listState = listState,
                bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
                sink = sink,
                modifier = Modifier.weight(1f),
            )
        }

        when (overlay) {
            is ScheduleOverlay.Review -> {
                BottomFade(150.dp, solidFraction = 0.4f, modifier = Modifier.align(Alignment.BottomCenter))
                ReviewCard(overlay, sink, Modifier.align(Alignment.BottomCenter))
            }

            is ScheduleOverlay.Move -> {
                BottomFade(150.dp, solidFraction = 0.4f, modifier = Modifier.align(Alignment.BottomCenter))
                MoveCard(overlay, sink, Modifier.align(Alignment.BottomCenter))
            }

            else -> if (state.planForMe) {
                BottomFade(132.dp, solidFraction = 0.52f, modifier = Modifier.align(Alignment.BottomCenter))
                AskBar(onClick = { sink(ScheduleEvent.OpenGoal) }, modifier = Modifier.align(Alignment.BottomCenter))
            }
        }

        when (overlay) {
            is ScheduleOverlay.DatePicker -> {
                FtScrim(onDismiss = { sink(ScheduleEvent.Close) })
                DatePickerCard(overlay, sink, Modifier.align(Alignment.TopCenter).fillMaxWidth())
            }

            is ScheduleOverlay.PlanSheet -> PlanSheet(overlay, sink)

            is ScheduleOverlay.Goal -> GoalSheet(overlay, sink)

            else -> Unit
        }
    }
}

// The week as columns, and a panel on the right that always shows Plan for me, or whatever is open.
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
private fun DesktopSchedule(
    state: ScheduleState,
    sink: (ScheduleEvent) -> Unit,
    directive: PaneScaffoldDirective,
    modifier: Modifier,
) {
    // There's no list to scroll, so a request to go to a date just makes it the one in view.
    LaunchedEffect(state.scrollRequest) {
        val request = state.scrollRequest ?: return@LaunchedEffect
        sink(ScheduleEvent.VisibleDateChanged(request.date))
        sink(ScheduleEvent.ScrollSettled)
    }
    val weekStart = weekStartOf(state.visibleDate)
    // With Plan for me off the panel only shows while a plan is open, and the week fills the window otherwise.
    val planOpen = state.overlay !is ScheduleOverlay.None && state.overlay !is ScheduleOverlay.DatePicker
    val panelOpen = state.planForMe || planOpen

    SupportingPaneScaffold(
        directive = directive,
        value = ThreePaneScaffoldValue(
            primary = PaneAdaptedValue.Expanded,
            secondary = if (panelOpen) PaneAdaptedValue.Expanded else PaneAdaptedValue.Hidden,
            tertiary = PaneAdaptedValue.Hidden,
        ),
        mainPane = {
            AnimatedPane {
                Box(Modifier.fillMaxSize().background(FtTheme.colors.background)) {
                    Column(Modifier.fillMaxSize()) {
                        ScheduleHeader(weekTitle(weekStart), sink, Modifier.statusBarsPadding(), byWeek = true)
                        WeekView(state.agenda, weekStart, sink, Modifier.weight(1f))
                    }
                    (state.overlay as? ScheduleOverlay.DatePicker)?.let { picker ->
                        FtScrim(onDismiss = { sink(ScheduleEvent.Close) })
                        DatePickerCard(picker, sink, Modifier.align(Alignment.TopCenter).fillMaxWidth())
                    }
                }
            }
        },
        supportingPane = {
            AnimatedPane {
                when (val overlay = state.overlay) {
                    is ScheduleOverlay.PlanSheet -> SidePanel { PlanSheetContent(overlay, sink) }
                    is ScheduleOverlay.Goal -> SidePanel(spacing = 16.dp) { GoalSheetContent(overlay, sink) }
                    is ScheduleOverlay.Review -> SidePanel { ReviewCard(overlay, sink) }
                    is ScheduleOverlay.Move -> SidePanel { MoveCard(overlay, sink) }
                    else -> SidePanel { PlanForMePrompt(state.planForMe, sink) }
                }
            }
        },
        modifier = modifier,
    )
}

// Plain keys only work while nothing is open, so they never get in the way of typing in a sheet.
// On desktop the arrows move a week, since the whole week is on screen.
private fun shortcut(event: KeyEvent, overlay: ScheduleOverlay, planForMe: Boolean, desktop: Boolean): ScheduleEvent? {
    if (event.type != KeyEventType.KeyDown) return null
    val command = event.isCtrlPressed || event.isMetaPressed
    return when {
        event.key == Key.Escape && overlay != ScheduleOverlay.None -> ScheduleEvent.Close
        overlay != ScheduleOverlay.None -> null
        command && event.key == Key.Comma -> ScheduleEvent.OpenSettings
        command && event.key == Key.K && planForMe -> ScheduleEvent.OpenGoal
        command -> null
        event.key == Key.DirectionLeft -> if (desktop) ScheduleEvent.PreviousWeek else ScheduleEvent.PreviousDay
        event.key == Key.DirectionRight -> if (desktop) ScheduleEvent.NextWeek else ScheduleEvent.NextDay
        event.key == Key.T -> ScheduleEvent.GoToToday
        else -> null
    }
}
