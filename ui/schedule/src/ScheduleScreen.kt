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
import org.freetime.ui.schedule.components.BottomFade
import org.freetime.ui.schedule.components.DatePickerCard
import org.freetime.ui.schedule.components.MoveCard
import org.freetime.ui.schedule.components.PlanSheet
import org.freetime.ui.schedule.components.ScheduleHeader

// The day-by-day list, with plans opening from the bottom.
@CircuitInject(ScheduleScreenKey::class, AppScope::class)
@Composable
fun ScheduleScreen(
    modifier: Modifier,
    state: ScheduleState,
) {
    val sink by rememberUpdatedState(state.eventSink)
    val agenda = state.agenda
    val overlay = state.overlay
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = agenda.firstDate.daysUntil(agenda.today))
    val topLinePx = with(LocalDensity.current) { 24.dp.toPx() }

    // Keyboard shortcuts work whenever the schedule has focus, so it takes focus back when a sheet closes.
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(overlay == ScheduleOverlay.None) { focusRequester.requestFocus() }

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

    Box(
        modifier
            .fillMaxSize()
            .background(FtTheme.colors.background)
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event -> shortcut(event, overlay)?.also(sink) != null },
    ) {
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
            is ScheduleOverlay.Move -> {
                BottomFade(150.dp, solidFraction = 0.4f, modifier = Modifier.align(Alignment.BottomCenter))
                MoveCard(overlay, sink, Modifier.align(Alignment.BottomCenter))
            }

            is ScheduleOverlay.DatePicker -> {
                FtScrim(onDismiss = { sink(ScheduleEvent.Close) })
                DatePickerCard(overlay, sink, Modifier.align(Alignment.TopCenter).fillMaxWidth())
            }

            is ScheduleOverlay.PlanSheet -> PlanSheet(overlay, sink)

            ScheduleOverlay.None -> Unit
        }
    }
}

// Plain keys only work while nothing is open, so they never get in the way of typing in a sheet.
private fun shortcut(event: KeyEvent, overlay: ScheduleOverlay): ScheduleEvent? {
    if (event.type != KeyEventType.KeyDown) return null
    val command = event.isCtrlPressed || event.isMetaPressed
    return when {
        event.key == Key.Escape && overlay != ScheduleOverlay.None -> ScheduleEvent.Close
        overlay != ScheduleOverlay.None -> null
        command && event.key == Key.Comma -> ScheduleEvent.OpenSettings
        command -> null
        event.key == Key.DirectionLeft -> ScheduleEvent.PreviousDay
        event.key == Key.DirectionRight -> ScheduleEvent.NextDay
        event.key == Key.T -> ScheduleEvent.GoToToday
        else -> null
    }
}
