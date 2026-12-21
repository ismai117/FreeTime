package org.freetime.ui.onboarding.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import org.freetime.designsystem.FtText
import org.freetime.designsystem.FtTextField
import org.freetime.designsystem.FtTheme
import org.freetime.designsystem.pressable

@Composable
fun AddOwnField(
    value: String,
    onValueChange: (String) -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val line = FtTheme.colors.line
    Row(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                val y = size.height - 0.5.dp.toPx()
                drawLine(line, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FtTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = "Something else",
            onDone = onAdd,
            modifier = Modifier
                .weight(1f)
                .height(52.dp),
        )
        Box(
            modifier = Modifier
                .height(52.dp)
                .pressable(onAdd)
                .padding(start = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            FtText("Add", style = FtTheme.typography.bodyMedium)
        }
    }
}
