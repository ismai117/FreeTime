package org.freetime.ui.schedule.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.freetime.designsystem.FtTheme

// The panel beside the agenda on wide windows. It holds what opens from the bottom on phones.
@Composable
fun SidePanel(
    modifier: Modifier = Modifier,
    spacing: Dp = 20.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val lineColor = FtTheme.colors.line
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(FtTheme.colors.surface)
            .drawBehind { drawLine(lineColor, Offset(0f, 0f), Offset(0f, size.height), strokeWidth = 1.dp.toPx()) }
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(spacing),
        content = content,
    )
}
