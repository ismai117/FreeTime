package org.freetime.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
fun FtChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
) {
    val colors = FtTheme.colors
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .height(44.dp)
            .pressable(onClick)
            .semantics { this.selected = selected },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .height(36.dp)
                .then(
                    if (selected) {
                        Modifier.background(colors.sun, shape)
                    } else {
                        Modifier.border(1.dp, colors.line, shape)
                    },
                )
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            FtText(
                text = text,
                style = FtTheme.typography.labelMedium,
                color = if (selected) colors.onSun else colors.ink,
            )
        }
    }
}

@Composable
fun FtChipRow(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
    )
}
