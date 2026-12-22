package org.freetime.designsystem

import androidx.compose.foundation.BasicTooltipBox
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberBasicTooltipState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupPositionProvider

// Names a button that only shows an icon: on hover with a mouse, or a long press on touch.
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FtTooltip(
    text: String,
    content: @Composable () -> Unit,
) {
    val colors = FtTheme.colors
    BasicTooltipBox(
        positionProvider = BelowAnchor,
        tooltip = {
            Box(Modifier.background(colors.ink, RoundedCornerShape(6.dp)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                FtText(text, style = FtTheme.typography.label, color = colors.background)
            }
        },
        state = rememberBasicTooltipState(isPersistent = false),
        focusable = false,
        content = content,
    )
}

// Centred under the button, kept inside the window.
private object BelowAnchor : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val x = anchorBounds.center.x - popupContentSize.width / 2
        val below = anchorBounds.bottom + 4
        val y = if (below + popupContentSize.height <=
            windowSize.height
        ) {
            below
        } else {
            anchorBounds.top - popupContentSize.height - 4
        }
        return IntOffset(x.coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0)), y)
    }
}
