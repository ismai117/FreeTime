package org.freetime.ui.schedule.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.freetime.designsystem.FtText
import org.freetime.designsystem.FtTheme
import org.freetime.designsystem.pressable

// Fades the list into the background behind whatever floats at the bottom.
@Composable
fun BottomFade(
    height: Dp,
    solidFraction: Float,
    modifier: Modifier = Modifier,
) {
    val background = FtTheme.colors.background
    Column(modifier.fillMaxWidth()) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(height)
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        1f - solidFraction to background,
                        1f to background,
                    ),
                ),
        )
        Box(
            Modifier
                .fillMaxWidth()
                .windowInsetsBottomHeight(WindowInsets.navigationBars)
                .background(background),
        )
    }
}

@Composable
fun AskBar(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FtTheme.colors
    Row(
        modifier = modifier
            .navigationBarsPadding()
            .padding(start = 12.dp, end = 12.dp, bottom = 20.dp)
            .fillMaxWidth()
            .height(60.dp)
            .floatingCard()
            .pressable(onClick)
            .padding(start = 20.dp, end = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FtText("What do you want time for?", color = colors.muted, maxLines = 1, modifier = Modifier.weight(1f))
        Box(
            modifier = Modifier
                .height(44.dp)
                .background(colors.sun, RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            FtText("Plan for me", style = FtTheme.typography.labelMedium, color = colors.onSun)
        }
    }
}
