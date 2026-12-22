package org.freetime.ui.onboarding.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.freetime.designsystem.FtText
import org.freetime.designsystem.FtTheme
import org.freetime.ui.onboarding.FreeDayUi
import org.freetime.ui.onboarding.SegmentKind
import routine.model.duration

private val QUARTER_HEIGHT = 4.dp

// Desktop setup: a workday from midnight to midnight, filling in as the questions are answered, with
// how much of it goes to each part.
@Composable
fun DayPreview(
    day: FreeDayUi,
    modifier: Modifier = Modifier,
) {
    val colors = FtTheme.colors
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.surface)
            .drawBehind { drawLine(colors.line, Offset(0f, 0f), Offset(0f, size.height), strokeWidth = 1.dp.toPx()) }
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            FtText("Your workday", style = FtTheme.typography.title, modifier = Modifier.semantics { heading() })
            FtText(day.label, color = colors.muted)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Row(
                modifier = Modifier
                    .height(QUARTER_HEIGHT * 96)
                    .semantics { contentDescription = "Your day from midnight to midnight, ${day.label}" },
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(Modifier.width(40.dp).fillMaxHeight()) {
                    for (hour in 0..24 step 6) {
                        FtText(
                            text = "${hour.toString().padStart(2, '0')}:00",
                            style = FtTheme.typography.caption,
                            color = colors.muted,
                            modifier = Modifier.offset(y = QUARTER_HEIGHT * (hour * 4) - 8.dp),
                        )
                    }
                }
                Column(Modifier.width(36.dp).fillMaxHeight().clip(RoundedCornerShape(8.dp))) {
                    day.segments.forEach { segment ->
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(QUARTER_HEIGHT * segment.quarters)
                                .background(segmentColor(segment.kind)),
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PARTS.forEach { (kind, name) ->
                    val minutes = day.segments.filter { it.kind == kind }.sumOf { it.quarters } * 15
                    if (minutes > 0) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(Modifier.size(10.dp).background(segmentColor(kind), CircleShape))
                            Column {
                                FtText(name, style = FtTheme.typography.bodyMedium)
                                FtText(duration(minutes), style = FtTheme.typography.label, color = colors.muted)
                            }
                        }
                    }
                }
            }
        }
    }
}

private val PARTS = listOf(
    SegmentKind.Free to "Free time",
    SegmentKind.Work to "Work",
    SegmentKind.Fixed to "Fixed routine",
    SegmentKind.Sleep to "Sleep and getting ready",
    SegmentKind.TooShort to "Gaps too short to use",
)
