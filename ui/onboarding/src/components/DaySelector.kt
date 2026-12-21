package org.freetime.ui.onboarding.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.freetime.designsystem.FtText
import org.freetime.designsystem.FtTheme
import org.freetime.designsystem.bleed
import org.freetime.designsystem.pressable
import routine.model.DAY_NAMES

@Composable
fun DaySelector(
    selected: Set<Int>,
    onToggle: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FtTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .bleed(start = 4.dp, end = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        DAY_NAMES.forEachIndexed { day, name ->
            val on = day in selected
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .pressable(onClick = { onToggle(day) }, role = Role.Checkbox)
                    .semantics {
                        contentDescription = name
                        this.selected = on
                    },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .then(if (on) Modifier.background(colors.busy, CircleShape) else Modifier),
                    contentAlignment = Alignment.Center,
                ) {
                    FtText(
                        text = name.take(1),
                        style = FtTheme.typography.labelMedium,
                        color = if (on) colors.ink else colors.muted,
                    )
                }
            }
        }
    }
}
