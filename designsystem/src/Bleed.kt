package org.freetime.designsystem

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset

fun Modifier.bleed(
    start: Dp = 0.dp,
    top: Dp = 0.dp,
    end: Dp = 0.dp,
    bottom: Dp = 0.dp,
): Modifier = layout { measurable, constraints ->
    val s = start.roundToPx()
    val t = top.roundToPx()
    val e = end.roundToPx()
    val b = bottom.roundToPx()
    val placeable = measurable.measure(constraints.offset(horizontal = s + e, vertical = t + b))
    val width = (placeable.width - s - e).coerceAtLeast(0)
    val height = (placeable.height - t - b).coerceAtLeast(0)
    layout(width, height) { placeable.place(-s, -t) }
}
