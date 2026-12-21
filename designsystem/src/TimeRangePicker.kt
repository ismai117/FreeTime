package org.freetime.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class TimeField { Start, End }

@Composable
fun FtTimeRangePicker(
    startLabel: String,
    endLabel: String,
    start: Int,
    end: Int,
    active: TimeField?,
    onFieldClick: (TimeField) -> Unit,
    onTimeChange: (TimeField, Int) -> Unit,
    modifier: Modifier = Modifier,
    large: Boolean = false,
) {
    val valueStyle = if (large) FtTheme.typography.displayLarge else FtTheme.typography.display
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            TimeFieldButton(startLabel, start, active, TimeField.Start, valueStyle, onFieldClick, Modifier.weight(1f))
            TimeFieldButton(endLabel, end, active, TimeField.End, valueStyle, onFieldClick, Modifier.weight(1f))
        }
        if (active != null) {
            FtTimeWheel(
                minutes = ((if (active == TimeField.End) end else start) % 1440 + 1440) % 1440,
                onChange = { onTimeChange(active, it) },
            )
        }
    }
}

@Composable
private fun TimeFieldButton(
    label: String,
    minutes: Int,
    active: TimeField?,
    field: TimeField,
    valueStyle: TextStyle,
    onClick: (TimeField) -> Unit,
    modifier: Modifier,
) {
    val colors = FtTheme.colors
    val isActive = active == field
    val line = if (isActive) colors.ink else colors.line
    val lineWidth = if (isActive) 2.dp else 1.dp
    Column(
        modifier = modifier
            .pressable(onClick = { onClick(field) })
            .semantics { stateDescription = if (isActive) "Editing" else "" }
            .drawBehind {
                val h = lineWidth.toPx()
                drawRect(line, topLeft = Offset(0f, size.height - h), size = Size(size.width, h))
            }
            .padding(bottom = 10.dp),
    ) {
        FtText(label, style = FtTheme.typography.label, color = colors.muted)
        FtText(
            text = clockText(minutes),
            style = valueStyle,
            color = if (active == null || isActive) colors.ink else colors.muted,
        )
    }
}

@Composable
fun FtTimeWheel(
    minutes: Int,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hour = minutes / 60
    val quarter = minutes % 60 / 15
    val current by rememberUpdatedState(minutes)
    Box(modifier = modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.TopCenter) {
        Box(
            Modifier
                .fillMaxWidth()
                .offset(y = 80.dp)
                .height(40.dp)
                .background(FtTheme.colors.track, RoundedCornerShape(12.dp)),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            WheelColumn(
                count = 24,
                label = { it.toString().padStart(2, '0') },
                selected = hour,
                onSelect = { onChange(it * 60 + current % 60) },
                description = "Hour",
            )
            FtText(
                ":",
                modifier = Modifier.height(40.dp),
                style = wheelStyle(),
            )
            WheelColumn(
                count = 4,
                label = { (it * 15).toString().padStart(2, '0') },
                selected = quarter,
                onSelect = { onChange(current / 60 * 60 + it * 15) },
                description = "Minutes",
            )
        }
    }
}

@Composable
private fun wheelStyle(): TextStyle =
    FtTheme.typography.body.copy(fontSize = 22.sp, lineHeight = 40.sp, fontWeight = FontWeight.Medium)

@Composable
private fun WheelColumn(
    count: Int,
    label: (Int) -> String,
    selected: Int,
    onSelect: (Int) -> Unit,
    description: String,
) {
    val state = rememberLazyListState(initialFirstVisibleItemIndex = selected)
    val itemPx = with(LocalDensity.current) { 40.dp.toPx() }
    val centered by remember {
        derivedStateOf {
            val extra = if (state.firstVisibleItemScrollOffset > itemPx / 2) 1 else 0
            (state.firstVisibleItemIndex + extra).coerceIn(0, count - 1)
        }
    }
    var syncing by remember { mutableStateOf(false) }
    val latestSelected by rememberUpdatedState(selected)
    val latestOnSelect by rememberUpdatedState(onSelect)

    // Follow the value when it changes from outside, unless the user is spinning the wheel.
    LaunchedEffect(selected) {
        if (!state.isScrollInProgress && centered != selected) {
            syncing = true
            state.animateScrollToItem(selected)
            syncing = false
        }
    }
    // Report the row in the middle as the user spins.
    LaunchedEffect(state) {
        snapshotFlow { centered }.collect { if (!syncing && it != latestSelected) latestOnSelect(it) }
    }

    val style = wheelStyle()
    val colors = FtTheme.colors
    LazyColumn(
        state = state,
        flingBehavior = rememberSnapFlingBehavior(state, SnapPosition.Center),
        contentPadding = PaddingValues(vertical = 80.dp),
        modifier = Modifier
            .size(width = 72.dp, height = 200.dp)
            .semantics { contentDescription = description }
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.4f to Color.Black,
                        0.6f to Color.Black,
                        1f to Color.Transparent,
                    ),
                    blendMode = BlendMode.DstIn,
                )
            },
    ) {
        items(count) { i ->
            val on = i == centered
            FtText(
                text = label(i),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .pressable(onClick = { onSelect(i) }),
                style = style.copy(fontWeight = if (on) FontWeight.Medium else FontWeight.Normal),
                color = if (on) colors.ink else colors.muted,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private fun clockText(minutes: Int): String {
    val m = (minutes % 1440 + 1440) % 1440
    return "${(m / 60).toString().padStart(2, '0')}:${(m % 60).toString().padStart(2, '0')}"
}
