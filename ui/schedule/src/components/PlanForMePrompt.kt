package org.freetime.ui.schedule.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.freetime.designsystem.FtText
import org.freetime.designsystem.FtTheme
import org.freetime.designsystem.pressable
import org.freetime.ui.schedule.ScheduleEvent

// What the desktop side panel shows when nothing else is open.
@Composable
fun ColumnScope.PlanForMePrompt(
    planForMe: Boolean,
    sink: (ScheduleEvent) -> Unit,
) {
    val colors = FtTheme.colors
    if (planForMe) {
        FtText("Plan for me", style = FtTheme.typography.title, modifier = Modifier.semantics { heading() })
        FtText(
            text = "Say what you want time for, and FreeTime finds it in your free time. " +
                "Nothing is added until you say yes.",
            color = colors.muted,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .background(colors.track, RoundedCornerShape(12.dp))
                .pressable(onClick = { sink(ScheduleEvent.OpenGoal) }, onClickLabel = "Plan for me")
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            FtText("What do you want time for?", color = colors.muted)
        }
    }
    FtText(
        text = "Tap a free slot in the week to add a plan yourself.",
        style = FtTheme.typography.label,
        color = colors.muted,
    )
}
