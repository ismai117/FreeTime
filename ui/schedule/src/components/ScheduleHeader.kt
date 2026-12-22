package org.freetime.ui.schedule.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.freetime.designsystem.FtIcon
import org.freetime.designsystem.FtIconButton
import org.freetime.designsystem.FtIcons
import org.freetime.designsystem.FtText
import org.freetime.designsystem.FtTheme
import org.freetime.designsystem.pressable
import org.freetime.ui.schedule.ScheduleEvent

@Composable
fun ScheduleHeader(
    monthTitle: String,
    sink: (ScheduleEvent) -> Unit,
    modifier: Modifier = Modifier,
    // The desktop week view steps a week at a time instead of a day.
    byWeek: Boolean = false,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .height(44.dp)
                .pressable(onClick = { sink(ScheduleEvent.OpenDatePicker) }, onClickLabel = "Choose a date")
                .semantics { heading() },
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FtText(monthTitle, style = FtTheme.typography.title)
            FtIcon(FtIcons.ChevronDown)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            FtIconButton(
                icon = FtIcons.ChevronLeft,
                contentDescription = if (byWeek) "Previous week" else "Previous day",
                onClick = { sink(if (byWeek) ScheduleEvent.PreviousWeek else ScheduleEvent.PreviousDay) },
            )
            Box(
                modifier = Modifier
                    .height(44.dp)
                    .pressable(onClick = { sink(ScheduleEvent.GoToToday) })
                    .padding(horizontal = 2.dp),
                contentAlignment = Alignment.Center,
            ) {
                FtText("Today", style = FtTheme.typography.bodyMedium)
            }
            FtIconButton(
                icon = FtIcons.ChevronRight,
                contentDescription = if (byWeek) "Next week" else "Next day",
                onClick = { sink(if (byWeek) ScheduleEvent.NextWeek else ScheduleEvent.NextDay) },
            )
            FtIconButton(FtIcons.Settings, "Settings", onClick = { sink(ScheduleEvent.OpenSettings) })
        }
    }
}
