package org.freetime.ui.schedule.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import org.freetime.designsystem.FtIcon
import org.freetime.designsystem.FtIcons
import org.freetime.designsystem.FtText
import org.freetime.designsystem.FtTheme
import org.freetime.designsystem.bleed
import org.freetime.designsystem.pressable
import org.freetime.ui.schedule.ScheduleEvent
import routine.model.clock
import routine.model.dayName
import routine.model.displayName
import routine.model.duration
import schedule.model.MoveProposal
import schedule.model.SlotKind
import schedule.model.Week
import schedule.model.timeline

@Immutable
data class AgendaUi(
    val week: Week,
    val proposal: MoveProposal?,
    val today: LocalDate,
    val now: Int,
    val firstDate: LocalDate,
    val dayCount: Int,
    val bottomPadding: Int,
) {
    fun dateAt(index: Int): LocalDate = firstDate.plus(index, DateTimeUnit.DAY)

    fun day(date: LocalDate): AgendaDay {
        val isToday = date == today
        val weekEnd = date.plus(6, DateTimeUnit.DAY)
        val month = { d: LocalDate -> d.month.displayName.take(3) }
        return AgendaDay(
            date = date,
            weekdayShort = date.dayName.take(3),
            number = date.day.toString(),
            description = "${date.dayName} ${date.day} ${date.month.displayName}",
            isToday = isToday,
            isPast = date < today,
            weekRange = if (date.dayOfWeek.ordinal == 0) {
                "${date.day}${if (date.month == weekEnd.month) {
                    ""
                } else {
                    " ${month(
                        date,
                    )}"
                }} – ${weekEnd.day} ${month(weekEnd)}"
            } else {
                null
            },
            rows = week.timeline(date, proposal).filter { it.kind != SlotKind.Quiet }.map { slot ->
                AgendaRow(
                    kind = slot.kind,
                    name = slot.name,
                    time = if (isToday && now >= slot.start && now < slot.end) {
                        "Now, until ${clock(slot.end)}"
                    } else {
                        "${clock(slot.start)} – ${clock(slot.end)}"
                    },
                    length = duration(slot.length),
                    start = slot.start,
                    end = slot.end,
                    planId = slot.plan?.id,
                )
            },
        )
    }
}

data class AgendaDay(
    val date: LocalDate,
    val weekdayShort: String,
    val number: String,
    val description: String,
    val isToday: Boolean,
    val isPast: Boolean,
    val weekRange: String?,
    val rows: List<AgendaRow>,
)

data class AgendaRow(
    val kind: SlotKind,
    val name: String,
    val time: String,
    val length: String,
    val start: Int,
    val end: Int,
    val planId: Long?,
)

@Composable
fun Agenda(
    agenda: AgendaUi,
    listState: LazyListState,
    bottomInset: Dp,
    sink: (ScheduleEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        state = listState,
        modifier = modifier,
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = agenda.bottomPadding.dp + bottomInset),
    ) {
        items(
            count = agenda.dayCount,
            key = { agenda.dateAt(it).toEpochDays() },
            contentType = { "day" },
        ) { index ->
            val date = agenda.dateAt(index)
            val day = remember(agenda, date) { agenda.day(date) }
            DaySection(day, sink)
        }
    }
}

@Composable
private fun DaySection(
    day: AgendaDay,
    sink: (ScheduleEvent) -> Unit,
) {
    val colors = FtTheme.colors
    Column(Modifier.padding(bottom = 24.dp).semantics { contentDescription = day.description }) {
        day.weekRange?.let {
            FtText(
                text = it,
                style = FtTheme.typography.label,
                color = colors.muted,
                modifier = Modifier.padding(start = 52.dp, top = 4.dp, bottom = 12.dp).semantics { heading() },
            )
        }
        Row {
            DayBadge(day)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                day.rows.forEach { row -> AgendaRowItem(row, day.date, sink) }
            }
        }
    }
}

// The weekday, and the date in a circle for today.
@Composable
private fun DayBadge(day: AgendaDay, modifier: Modifier = Modifier) {
    val colors = FtTheme.colors
    val dayColor = if (day.isPast) colors.muted else colors.ink
    Column(modifier.width(36.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        FtText(day.weekdayShort, style = FtTheme.typography.caption, color = dayColor)
        Box(
            modifier = Modifier
                .size(36.dp)
                .then(if (day.isToday) Modifier.background(colors.ink, CircleShape) else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            FtText(
                text = day.number,
                style = FtTheme.typography.headline.copy(fontWeight = FtTheme.typography.bodyMedium.fontWeight),
                color = if (day.isToday) colors.inverse else dayColor,
            )
        }
    }
}

@Composable
private fun AgendaRowItem(
    row: AgendaRow,
    date: LocalDate,
    sink: (ScheduleEvent) -> Unit,
) {
    val colors = FtTheme.colors
    val shape = RoundedCornerShape(12.dp)
    val base = Modifier.fillMaxWidth().heightIn(min = 44.dp).clip(shape)
    when (row.kind) {
        SlotKind.Work -> Block(row, base.background(colors.workBackground), colors.workText, colors.workText)

        SlotKind.Fixed -> Block(row, base.background(colors.fixedBackground), colors.fixedText, colors.fixedText)

        SlotKind.Plan -> Block(
            row = row,
            modifier = base
                .background(colors.sun)
                .pressable(onClick = { row.planId?.let { sink(ScheduleEvent.TapPlan(it, date)) } }),
            nameColor = colors.onSun,
            timeColor = colors.onSun,
        )

        SlotKind.Moved -> Block(
            row = row,
            modifier = base.background(colors.track),
            nameColor = colors.muted,
            timeColor = colors.muted,
            strike = true,
        )

        SlotKind.Free -> Row(
            modifier = base
                .background(colors.tint)
                .pressable(
                    onClick = { sink(ScheduleEvent.TapFreeTime(date, row.start, row.end)) },
                    onClickLabel = "Add something",
                )
                .semantics(mergeDescendants = true) {
                    contentDescription = "${row.length} free from ${clock(row.start)}. Add something"
                }
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f).bleed(start = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FtIcon(FtIcons.Plus)
                FtText("${row.length} free", style = FtTheme.typography.bodyMedium)
            }
            FtText(row.time, style = FtTheme.typography.label, color = colors.muted)
        }

        SlotKind.Suggested -> Block(
            row = row,
            modifier = base.border(1.5.dp, colors.sun, shape),
            nameColor = colors.ink,
            timeColor = colors.ink,
        )

        SlotKind.Quiet -> Unit
    }
}

@Composable
private fun Block(
    row: AgendaRow,
    modifier: Modifier,
    nameColor: Color,
    timeColor: Color,
    strike: Boolean = false,
) {
    Row(
        modifier = modifier.padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FtText(
            text = row.name,
            style = FtTheme.typography.bodyMedium,
            color = nameColor,
            maxLines = 1,
            textDecoration = if (strike) TextDecoration.LineThrough else null,
            modifier = Modifier.weight(1f),
        )
        FtText(row.time, style = FtTheme.typography.label, color = timeColor)
    }
}
