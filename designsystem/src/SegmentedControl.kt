package org.freetime.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

@Composable
fun FtSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    segmentWidth: Dp? = null,
) {
    val colors = FtTheme.colors
    val segmentShape = RoundedCornerShape(8.dp)
    Row(
        modifier = modifier
            .background(colors.track, RoundedCornerShape(12.dp))
            .padding(4.dp),
    ) {
        options.forEachIndexed { index, option ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .then(if (segmentWidth != null) Modifier.width(segmentWidth) else Modifier.weight(1f))
                    .height(44.dp)
                    .then(
                        if (selected) {
                            Modifier
                                .dropShadow(
                                    segmentShape,
                                    Shadow(radius = 2.dp, color = Color(0x1A0C0D10), offset = DpOffset(0.dp, 1.dp)),
                                )
                                .background(colors.background, segmentShape)
                        } else {
                            Modifier
                        },
                    )
                    .pressable(onClick = { onSelect(index) }, role = Role.Tab)
                    .semantics { this.selected = selected },
                contentAlignment = Alignment.Center,
            ) {
                FtText(
                    text = option,
                    style = FtTheme.typography.labelMedium,
                    color = if (selected) colors.ink else colors.muted,
                )
            }
        }
    }
}
