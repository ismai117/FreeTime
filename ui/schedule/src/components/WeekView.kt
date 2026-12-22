package org.freetime.ui.schedule.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import org.freetime.designsystem.FtText
import org.freetime.designsystem.FtTheme
import org.freetime.ui.schedule.ScheduleEvent
import routine.model.clock
import routine.model.displayName

private val HOUR_HEIGHT = 56.dp
private val HOURS_WIDTH = 48.dp
private val MIN_BLOCK_HEIGHT = 24.dp

private fun minutes(count: Int): Dp = HOUR_HEIGHT * (count / 60f)

// The desktop schedule, like a calendar's week view: Monday to Sunday side by side on a time grid,
// so each block is as tall as it is long and the free time shows at a glance.
@Composable
fun WeekView(
    agenda: AgendaUi,
    weekStart: LocalDate,
    sink: (ScheduleEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FtTheme.colors
    val days = remember(agenda, weekStart) { (0..6).map { agenda.day(weekStart.plus(it, DateTimeUnit.DAY)) } }
    // From the earliest start to the latest end this week, on the hour.
    val rows = days.flatMap { it.rows }
    val first = (rows.minOfOrNull { it.start } ?: (7 * 60)) / 60 * 60
    val last = ((rows.maxOfOrNull { it.end } ?: (22 * 60)).coerceAtMost(24 * 60) + 59) / 60 * 60
    val gridHeight = minutes(last - first)

    Column(modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(start = 16.dp + HOURS_WIDTH, end = 16.dp, bottom = 8.dp)) {
            days.forEach { DayBadge(it, Modifier.weight(1f)) }
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        ) {
            Box(Modifier.width(HOURS_WIDTH).height(gridHeight)) {
                for (minute in first until last step 60) {
                    FtText(
                        text = clock(minute),
                        style = FtTheme.typography.caption,
                        color = colors.muted,
                        modifier = Modifier.offset(y = minutes(minute - first) - 8.dp),
                    )
                }
            }
            days.forEach { day ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(gridHeight)
                        .semantics { contentDescription = day.description }
                        .drawWithContent {
                            for (minute in first..last step 60) {
                                val y = minutes(minute - first).toPx()
                                drawLine(colors.line, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
                            }
                            drawContent()
                            // The time now, drawn over the blocks so it's always visible.
                            if (day.isToday && agenda.now in first..last) {
                                val y = minutes(agenda.now - first).toPx()
                                drawLine(colors.ink, Offset(0f, y), Offset(size.width, y), strokeWidth = 2.dp.toPx())
                                drawCircle(colors.ink, radius = 4.dp.toPx(), center = Offset(0f, y))
                            }
                        }
                        .padding(horizontal = 3.dp),
                ) {
                    day.rows.forEach { row ->
                        val top = minutes(row.start.coerceAtLeast(first) - first)
                        val height = (minutes(row.end.coerceAtMost(last) - row.start.coerceAtLeast(first)) - 2.dp)
                            .coerceAtLeast(MIN_BLOCK_HEIGHT)
                        Box(Modifier.fillMaxWidth().offset(y = top + 1.dp).height(height)) {
                            AgendaRowItem(row, day.date, agenda.reviewing, sink, compact = true)
                        }
                    }
                }
            }
        }
    }
}

// The Monday of the week [date] is in.
fun weekStartOf(date: LocalDate): LocalDate = date.minus(date.dayOfWeek.ordinal, DateTimeUnit.DAY)

// "21 – 27 December", or "29 Dec – 4 Jan" when the week crosses into another month.
fun weekTitle(start: LocalDate): String {
    val end = start.plus(6, DateTimeUnit.DAY)
    return if (start.month == end.month) {
        "${start.day} – ${end.day} ${end.month.displayName}"
    } else {
        "${start.day} ${start.month.displayName.take(3)} – ${end.day} ${end.month.displayName.take(3)}"
    }
}
