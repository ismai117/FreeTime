package org.freetime.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.slack.circuit.codegen.annotations.CircuitInject
import dev.zacsweers.metro.AppScope
import org.freetime.core.screenkeys.SettingsScreenKey

@CircuitInject(SettingsScreenKey::class, AppScope::class)
@Composable
fun SettingsScreen(
    modifier: Modifier,
    state: SettingsState,
) {
    val sink = state.eventSink

    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 8.dp, vertical = 12.dp),
    ) {
        TextButton(onClick = { sink(SettingsEvent.NavigateBack) }) {
            Text("Back")
        }

        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )

        TextButton(onClick = { sink(SettingsEvent.RestartSetup) }) {
            Text("Go through setup again")
        }
    }
}
