package org.freetime.ui.onboarding.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.freetime.designsystem.FtText
import org.freetime.designsystem.FtTheme
import org.freetime.ui.onboarding.FreeDayUi
import org.freetime.ui.onboarding.SegmentKind

@Composable
fun FreeDayBar(
    day: FreeDayUi,
    modifier: Modifier = Modifier,
) {
    val colors = FtTheme.colors
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FtText(day.label, style = FtTheme.typography.label, color = colors.muted)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .semantics { contentDescription = "Your day from midnight to midnight, ${day.label}" },
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            day.segments.forEach { segment ->
                val color = segmentColor(segment.kind)
                Box(
                    Modifier
                        .weight(segment.quarters.toFloat())
                        .fillMaxHeight()
                        .background(color),
                )
            }
        }
    }
}

@Composable
internal fun segmentColor(kind: SegmentKind): Color {
    val colors = FtTheme.colors
    return when (kind) {
        SegmentKind.Free -> colors.sun
        SegmentKind.TooShort -> colors.busy
        SegmentKind.Sleep -> colors.sleep
        SegmentKind.Fixed -> colors.fixed
        SegmentKind.Work -> colors.work
    }
}
