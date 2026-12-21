package org.freetime.ui.settings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import org.freetime.designsystem.FtText
import org.freetime.designsystem.FtTextButton
import org.freetime.designsystem.FtTheme
import org.freetime.ui.settings.AiModelAction
import org.freetime.ui.settings.AiModelUi

@Composable
fun AiModelRow(
    model: AiModelUi,
    onAction: (AiModelAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FtTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 76.dp)
            .padding(vertical = 12.dp)
            .drawBehind {
                val y = size.height - 0.5.dp.toPx()
                drawLine(colors.line, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 16.dp)) {
            FtText("AI model")
            FtText(model.status, style = FtTheme.typography.label, color = colors.muted)
            model.progress?.let { progress ->
                Box(
                    Modifier
                        .padding(top = 8.dp)
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(colors.line, RoundedCornerShape(2.dp)),
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(progress.coerceIn(0f, 1f))
                            .height(4.dp)
                            .background(colors.sun, RoundedCornerShape(2.dp)),
                    )
                }
            }
        }
        model.action?.let { action ->
            FtTextButton(
                text = action.label,
                onClick = { onAction(action) },
                color = if (action == AiModelAction.REMOVE ||
                    action == AiModelAction.CANCEL
                ) {
                    colors.muted
                } else {
                    colors.ink
                },
                horizontalPadding = 8.dp,
            )
        }
    }
}
