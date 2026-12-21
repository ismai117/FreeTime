package org.freetime.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun FtPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(52.dp)
            .background(FtTheme.colors.ink, RoundedCornerShape(16.dp))
            .pressable(onClick),
        contentAlignment = Alignment.Center,
    ) {
        FtText(text, style = FtTheme.typography.bodyMedium, color = FtTheme.colors.inverse)
    }
}

@Composable
fun FtTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 44.dp,
    color: Color = FtTheme.colors.muted,
    horizontalPadding: Dp = 0.dp,
) {
    Box(
        modifier = modifier
            .height(height)
            .pressable(onClick)
            .padding(horizontal = horizontalPadding),
        contentAlignment = Alignment.Center,
    ) {
        FtText(text, color = color)
    }
}
