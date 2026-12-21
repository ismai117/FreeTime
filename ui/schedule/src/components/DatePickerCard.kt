package org.freetime.ui.schedule.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import org.freetime.designsystem.FtIcon
import org.freetime.designsystem.FtIconButton
import org.freetime.designsystem.FtIcons
import org.freetime.designsystem.FtText
import org.freetime.designsystem.FtTheme
import org.freetime.designsystem.enterFrom
import org.freetime.designsystem.pressable
import org.freetime.ui.schedule.ScheduleEvent
import org.freetime.ui.schedule.ScheduleOverlay
import routine.model.DAY_NAMES
import routine.model.MONTH_NAMES
import routine.model.weekday

@Composable
fun DatePickerCard(
    picker: ScheduleOverlay.DatePicker,
    sink: (ScheduleEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .statusBarsPadding()
            .padding(12.dp)
            .fillMaxWidth()
            .enterFrom((-16).dp, durationMillis = 220)
            .floatingCard()
            .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 12.dp)
            .semantics { contentDescription = "Choose a date" },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .height(44.dp)
                    .pressable(
                        onClick = { sink(ScheduleEvent.ToggleMonths) },
                        onClickLabel = if (picker.showMonths) "Show days" else "Choose month and year",
                    )
                    .padding(start = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FtText(
                    text = if (picker.showMonths) {
                        "${picker.year}"
                    } else {
                        "${MONTH_NAMES[picker.month - 1]} ${picker.year}"
                    },
                    style = FtTheme.typography.headline,
                )
                FtIcon(FtIcons.ChevronDown)
            }
            Row {
                FtIconButton(FtIcons.ChevronLeft, "Back", onClick = { sink(ScheduleEvent.PickerBack) })
                FtIconButton(FtIcons.ChevronRight, "Forward", onClick = { sink(ScheduleEvent.PickerForward) })
            }
        }
        if (picker.showMonths) MonthGrid(picker, sink) else DayGrid(picker, sink)
    }
}

@Composable
private fun DayGrid(picker: ScheduleOverlay.DatePicker, sink: (ScheduleEvent) -> Unit) {
    val colors = FtTheme.colors
    val first = LocalDate(picker.year, picker.month, 1)
    val days = (0 until 31).map { first.plus(it, DateTimeUnit.DAY) }.filter { it.month == first.month }
    val cells: List<LocalDate?> = List(first.weekday) { null } + days

    Column {
        Row {
            DAY_NAMES.forEach {
                FtText(
                    text = it.take(1),
                    style = FtTheme.typography.caption.copy(fontWeight = FontWeight.Normal, lineHeight = 32.sp),
                    color = colors.muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        cells.chunked(7).forEach { week ->
            Row {
                week.forEach { date ->
                    Box(Modifier.weight(1f).height(44.dp), contentAlignment = Alignment.Center) {
                        if (date != null) DayCell(date, picker, sink)
                    }
                }
                repeat(7 - week.size) { Box(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun DayCell(date: LocalDate, picker: ScheduleOverlay.DatePicker, sink: (ScheduleEvent) -> Unit) {
    val colors = FtTheme.colors
    val selected = date == picker.selected
    val today = date == picker.today
    Box(
        modifier = Modifier
            .size(44.dp)
            .pressable(onClick = { sink(ScheduleEvent.PickDate(date)) })
            .semantics { contentDescription = "${date.day} ${MONTH_NAMES[picker.month - 1]} ${picker.year}" },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .then(
                    when {
                        selected -> Modifier.background(colors.ink, CircleShape)
                        today -> Modifier.background(colors.tint, CircleShape)
                        else -> Modifier
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            FtText(
                text = date.day.toString(),
                style = if (selected) FtTheme.typography.bodyMedium else FtTheme.typography.body,
                color = if (selected) colors.inverse else colors.ink,
            )
        }
    }
}

@Composable
private fun MonthGrid(picker: ScheduleOverlay.DatePicker, sink: (ScheduleEvent) -> Unit) {
    val colors = FtTheme.colors
    Column(Modifier.padding(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        MONTH_NAMES.chunked(3).forEachIndexed { row, names ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                names.forEachIndexed { column, name ->
                    val month = row * 3 + column + 1
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .background(
                                if (month ==
                                    picker.month
                                ) {
                                    colors.track
                                } else {
                                    colors.surface
                                },
                                RoundedCornerShape(12.dp),
                            )
                            .pressable(onClick = { sink(ScheduleEvent.PickMonth(month)) }),
                        contentAlignment = Alignment.Center,
                    ) {
                        FtText(name)
                    }
                }
            }
        }
    }
}
