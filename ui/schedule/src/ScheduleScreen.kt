package org.freetime.ui.schedule

import androidx.compose.foundation.background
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import org.freetime.ui.schedule.components.MoveCard
import org.freetime.ui.schedule.components.PlanSheet
import org.freetime.ui.schedule.components.ReviewCard
import org.freetime.ui.schedule.components.ScheduleHeader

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

    Box(modifier = modifier.fillMaxSize().background(FtTheme.colors.background)) {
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
