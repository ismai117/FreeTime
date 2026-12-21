package org.freetime.ui.schedule

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.slack.circuit.codegen.annotations.CircuitInject
import dev.zacsweers.metro.AppScope
import org.freetime.core.screenkeys.ScheduleScreenKey

@CircuitInject(ScheduleScreenKey::class, AppScope::class)
@Composable
fun ScheduleScreen(
    modifier: Modifier,
    state: ScheduleState,
) {
    val sink = state.eventSink

    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(start = 20.dp, end = 8.dp, top = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Schedule",
                style = MaterialTheme.typography.headlineSmall,
            )

            TextButton(onClick = { sink(ScheduleEvent.OpenSettings) }) {
                Text("Settings")
            }
        }

        Text(
            text = "Your days and free time will show here.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 16.dp, end = 12.dp),
        )
    }
}
