package org.freetime.ui.schedule.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import org.freetime.designsystem.FtColors
import org.freetime.designsystem.FtText
import org.freetime.designsystem.FtTheme
import org.freetime.designsystem.pressable

// The design's floating cards: a 1 px ring and two soft shadows.
@Composable
fun Modifier.floatingCard(): Modifier {
    val colors = FtTheme.colors
    val shape = RoundedCornerShape(24.dp)
    return this
        .dropShadow(shape, Shadow(radius = 6.dp, color = Color(0x0A0C0D10), offset = DpOffset(0.dp, 2.dp)))
        .dropShadow(shape, Shadow(radius = 32.dp, color = Color(0x1F0C0D10), offset = DpOffset(0.dp, 12.dp)))
        .background(colors.surface, shape)
        .border(1.dp, colors.line, shape)
}

@Composable
fun FtSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(52.dp)
            .background(FtTheme.colors.track, RoundedCornerShape(16.dp))
            .pressable(onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        FtText(text, style = FtTheme.typography.bodyMedium)
    }
}

@Composable
fun FtSwitch(checked: Boolean, modifier: Modifier = Modifier) {
    val colors = FtTheme.colors
    Box(
        modifier = modifier
            .size(width = 44.dp, height = 26.dp)
            .background(if (checked) colors.sun else colors.off, RoundedCornerShape(13.dp)),
    ) {
        Box(
            Modifier
                .offset(x = if (checked) 21.dp else 3.dp, y = 3.dp)
                .size(20.dp)
                .background(if (checked) FtColors.Ink else Color.White, CircleShape),
        )
    }
}
