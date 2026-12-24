package org.freetime.ui.schedule.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.freetime.designsystem.FtPrimaryButton
import org.freetime.designsystem.FtText
import org.freetime.designsystem.FtTextButton
import org.freetime.designsystem.FtTheme
import org.freetime.designsystem.bleed
import org.freetime.designsystem.enterFrom
import org.freetime.ui.schedule.ScheduleEvent
import org.freetime.ui.schedule.ScheduleOverlay

@Composable
fun MoveCard(
    move: ScheduleOverlay.Move,
    sink: (ScheduleEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .navigationBarsPadding()
            .padding(12.dp)
            .fillMaxWidth()
            .enterFrom(60.dp)
            .floatingCard()
            .padding(20.dp)
            .semantics { paneTitle = "Suggested new time" },
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            FtText(move.title, style = FtTheme.typography.headline, modifier = Modifier.semantics { heading() })
            FtText(move.why, style = FtTheme.typography.label, color = FtTheme.colors.muted)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FtPrimaryButton("Move it", onClick = { sink(ScheduleEvent.Accept) }, modifier = Modifier.weight(1f))
            FtSecondaryButton("Another time", onClick = { sink(ScheduleEvent.AnotherTime) })
        }
        FtTextButton(
            text = "Keep it as planned",
            onClick = { sink(ScheduleEvent.Close) },
            modifier = Modifier.fillMaxWidth().bleed(top = 8.dp, bottom = 12.dp),
        )
    }
}
