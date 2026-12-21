package org.freetime.ui.schedule.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import org.freetime.designsystem.FtChip
import org.freetime.designsystem.FtChipRow
import org.freetime.designsystem.FtPrimaryButton
import org.freetime.designsystem.FtText
import org.freetime.designsystem.FtTextButton
import org.freetime.designsystem.FtTheme
import org.freetime.designsystem.bleed
import org.freetime.designsystem.enterFrom
import org.freetime.ui.schedule.ScheduleEvent
import org.freetime.ui.schedule.ScheduleOverlay

@Composable
fun ReviewCard(
    review: ScheduleOverlay.Review,
    sink: (ScheduleEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    SuggestionCard("Suggested times", review.title, review.why, modifier) {
        FtChipRow(Modifier.bleed(top = 4.dp, bottom = 4.dp)) {
            review.sessions.forEach { session ->
                FtChip(text = session.label, onClick = { sink(ScheduleEvent.ShowDay(session.date)) })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FtPrimaryButton(review.acceptLabel, onClick = {
                sink(ScheduleEvent.Accept)
            }, modifier = Modifier.weight(1f))
            FtTextButton("Not now", onClick = { sink(ScheduleEvent.Close) }, height = 52.dp, horizontalPadding = 16.dp)
        }
    }
}

@Composable
fun MoveCard(
    move: ScheduleOverlay.Move,
    sink: (ScheduleEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    SuggestionCard("Suggested new time", move.title, move.why, modifier) {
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

@Composable
private fun SuggestionCard(
    label: String,
    title: String,
    why: String,
    modifier: Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .navigationBarsPadding()
            .padding(12.dp)
            .fillMaxWidth()
            .enterFrom(60.dp)
            .floatingCard()
            .padding(20.dp)
            .semantics { paneTitle = label },
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            FtText(title, style = FtTheme.typography.headline, modifier = Modifier.semantics { heading() })
            FtText(why, style = FtTheme.typography.label, color = FtTheme.colors.muted)
        }
        content()
    }
}
