package org.freetime.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Only draws the switch; the row around it handles the tap, so the whole row is the target.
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
