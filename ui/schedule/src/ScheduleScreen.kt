package org.freetime.ui.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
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
import org.freetime.ui.schedule.components.PlanSheet
import org.freetime.ui.schedule.components.PlanSheetContent
import org.freetime.ui.schedule.components.ReviewCard
import org.freetime.ui.schedule.components.ScheduleHeader
import org.freetime.ui.schedule.components.SidePanel

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@CircuitInject(ScheduleScreenKey::class, AppScope::class)
@Composable
fun ScheduleScreen(
    modifier: Modifier,
    state: ScheduleState,
) {
    val sink by rememberUpdatedState(state.eventSink)
    val agenda = state.agenda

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

    // Keyboard shortcuts work whenever the schedule has focus, so it takes focus back when a sheet closes.
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(state.overlay == ScheduleOverlay.None) { focusRequester.requestFocus() }
    val shortcuts = Modifier
        .focusRequester(focusRequester)
        .focusable()
        .onPreviewKeyEvent { event -> shortcut(event, state.overlay, state.planForMe)?.also(sink) != null }

    // Phones and narrow windows have room for one pane, so plans and Plan for me open from the bottom.
    // Wide windows (desktop, tablets in landscape) show them in a panel beside the agenda instead.
    val directive = calculatePaneScaffoldDirective(currentWindowAdaptiveInfo())
    if (directive.maxHorizontalPartitions < 2) {
        Box(modifier.fillMaxSize().background(FtTheme.colors.background).then(shortcuts)) {
            ScheduleMain(state, listState, sink, cardsInPanel = false)
            when (val overlay = state.overlay) {
                is ScheduleOverlay.PlanSheet -> PlanSheet(overlay, sink)
                is ScheduleOverlay.Goal -> GoalSheet(overlay, sink)
                else -> Unit
            }
        }
        return
    }

    val panelOpen = state.overlay.inPanel()
    SupportingPaneScaffold(
        directive = directive,
        value = ThreePaneScaffoldValue(
            primary = PaneAdaptedValue.Expanded,
            secondary = if (panelOpen) PaneAdaptedValue.Expanded else PaneAdaptedValue.Hidden,
            tertiary = PaneAdaptedValue.Hidden,
        ),
        mainPane = {
            AnimatedPane { ScheduleMain(state, listState, sink, cardsInPanel = true) }
        },
        supportingPane = {
            AnimatedPane {
                when (val overlay = state.overlay) {
                    is ScheduleOverlay.PlanSheet -> SidePanel { PlanSheetContent(overlay, sink) }
                    is ScheduleOverlay.Goal -> SidePanel(spacing = 16.dp) { GoalSheetContent(overlay, sink) }
                    is ScheduleOverlay.Review -> SidePanel { ReviewCard(overlay, sink) }
                    is ScheduleOverlay.Move -> SidePanel { MoveCard(overlay, sink) }
                    else -> Unit
                }
            }
        },
        modifier = modifier.fillMaxSize().background(FtTheme.colors.background).then(shortcuts),
    )
}

// Plain keys only work while nothing is open, so they never get in the way of typing in a sheet.
private fun shortcut(event: KeyEvent, overlay: ScheduleOverlay, planForMe: Boolean): ScheduleEvent? {
    if (event.type != KeyEventType.KeyDown) return null
    val command = event.isCtrlPressed || event.isMetaPressed
    return when {
        event.key == Key.Escape && overlay != ScheduleOverlay.None -> ScheduleEvent.Close
        overlay != ScheduleOverlay.None -> null
        command && event.key == Key.Comma -> ScheduleEvent.OpenSettings
        command && event.key == Key.K && planForMe -> ScheduleEvent.OpenGoal
        command -> null
        event.key == Key.DirectionLeft -> ScheduleEvent.PreviousDay
        event.key == Key.DirectionRight -> ScheduleEvent.NextDay
        event.key == Key.T -> ScheduleEvent.GoToToday
        else -> null
    }
}

// On a desktop the agenda would otherwise stretch across the whole window.
private val MAX_CONTENT_WIDTH = 760.dp

// What moves into the side panel on wide windows. The date picker stays as a dropdown under the header.
private fun ScheduleOverlay.inPanel(): Boolean =
    this is ScheduleOverlay.PlanSheet ||
        this is ScheduleOverlay.Goal ||
        this is ScheduleOverlay.Review ||
        this is ScheduleOverlay.Move

// The header, agenda and ask bar, with the suggestion cards and date picker on top.
@Composable
private fun ScheduleMain(
    state: ScheduleState,
    listState: LazyListState,
    sink: (ScheduleEvent) -> Unit,
    cardsInPanel: Boolean,
) {
    val overlay = state.overlay
    Box(Modifier.fillMaxSize().background(FtTheme.colors.background)) {
        Column(Modifier.fillMaxHeight().widthIn(max = MAX_CONTENT_WIDTH).align(Alignment.TopCenter)) {
            ScheduleHeader(state.monthTitle, sink, Modifier.statusBarsPadding())
            Agenda(
                agenda = state.agenda,
                listState = listState,
                bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
                sink = sink,
                modifier = Modifier.weight(1f),
            )
        }

        when {
            overlay is ScheduleOverlay.Review && !cardsInPanel -> {
                BottomFade(150.dp, solidFraction = 0.4f, modifier = Modifier.align(Alignment.BottomCenter))
                ReviewCard(overlay, sink, Modifier.align(Alignment.BottomCenter))
            }

            overlay is ScheduleOverlay.Move && !cardsInPanel -> {
                BottomFade(150.dp, solidFraction = 0.4f, modifier = Modifier.align(Alignment.BottomCenter))
                MoveCard(overlay, sink, Modifier.align(Alignment.BottomCenter))
            }

            state.planForMe && !(cardsInPanel && overlay.inPanel()) &&
                overlay !is ScheduleOverlay.Review && overlay !is ScheduleOverlay.Move -> {
                BottomFade(132.dp, solidFraction = 0.52f, modifier = Modifier.align(Alignment.BottomCenter))
                AskBar(
                    onClick = { sink(ScheduleEvent.OpenGoal) },
                    modifier = Modifier.align(Alignment.BottomCenter).widthIn(max = MAX_CONTENT_WIDTH),
                )
            }
        }

        if (overlay is ScheduleOverlay.DatePicker) {
            FtScrim(onDismiss = { sink(ScheduleEvent.Close) })
            DatePickerCard(overlay, sink, Modifier.align(Alignment.TopCenter).fillMaxWidth())
        }
    }
}
