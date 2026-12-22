package org.freetime.ui.schedule.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.freetime.designsystem.FtBottomSheet
import org.freetime.designsystem.FtChip
import org.freetime.designsystem.FtChipRow
import org.freetime.designsystem.FtIconButton
import org.freetime.designsystem.FtIcons
import org.freetime.designsystem.FtPrimaryButton
import org.freetime.designsystem.FtText
import org.freetime.designsystem.FtTextField
import org.freetime.designsystem.FtTheme
import org.freetime.designsystem.bleed
import org.freetime.ui.schedule.ScheduleEvent
import org.freetime.ui.schedule.ScheduleOverlay

@Composable
fun GoalSheet(
    goal: ScheduleOverlay.Goal,
    sink: (ScheduleEvent) -> Unit,
) {
    FtBottomSheet(onDismiss = { sink(ScheduleEvent.Close) }, spacing = 16.dp) { GoalSheetContent(goal, sink) }
}

// Shown in a bottom sheet on phones and in the side panel on wide windows.
@Composable
fun ColumnScope.GoalSheetContent(
    goal: ScheduleOverlay.Goal,
    sink: (ScheduleEvent) -> Unit,
) {
    val colors = FtTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FtText(
            text = "What do you want time for?",
            style = FtTheme.typography.title,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        FtIconButton(FtIcons.Close, "Close", onClick = {
            sink(ScheduleEvent.Close)
        }, modifier = Modifier.bleed(end = 12.dp))
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .background(colors.track, RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            FtTextField(
                value = goal.text,
                onValueChange = { sink(ScheduleEvent.GoalChanged(it)) },
                placeholder = "Say what, and how often",
                onDone = { sink(ScheduleEvent.FindTime) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        FtChipRow {
            goal.examples.forEach { example ->
                FtChip(
                    text = example,
                    selected = example == goal.text,
                    onClick = { sink(ScheduleEvent.GoalChanged(example)) },
                )
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FtPrimaryButton(if (goal.finding) "Finding time…" else "Find time", onClick = {
            sink(ScheduleEvent.FindTime)
        }, modifier = Modifier.fillMaxWidth())
        FtText(
            text = "Nothing is added until you say yes.",
            style = FtTheme.typography.label,
            color = colors.muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
