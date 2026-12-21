package org.freetime.ui.onboarding.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.freetime.designsystem.FtBottomSheet
import org.freetime.designsystem.FtIconButton
import org.freetime.designsystem.FtIcons
import org.freetime.designsystem.FtPrimaryButton
import org.freetime.designsystem.FtText
import org.freetime.designsystem.FtTextButton
import org.freetime.designsystem.FtTheme
import org.freetime.designsystem.FtTimeRangePicker
import org.freetime.designsystem.bleed
import org.freetime.ui.onboarding.FixedSheetUi
import org.freetime.ui.onboarding.OnboardingEvent

@Composable
fun FixedItemSheet(
    sheet: FixedSheetUi,
    sink: (OnboardingEvent) -> Unit,
) {
    val close = { sink(OnboardingEvent.CloseFixedItem) }
    FtBottomSheet(onDismiss = close) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FtText(
                text = sheet.name,
                style = FtTheme.typography.title,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
            FtIconButton(FtIcons.Close, "Close", onClick = close, modifier = Modifier.bleed(end = 12.dp))
        }

        FtTimeRangePicker(
            startLabel = sheet.times.startLabel,
            endLabel = sheet.times.endLabel,
            start = sheet.times.start,
            end = sheet.times.end,
            active = sheet.times.active,
            onFieldClick = { sink(OnboardingEvent.SelectFixedTimeField(it)) },
            onTimeChange = { field, minutes -> sink(OnboardingEvent.ChangeFixedTime(field, minutes)) },
        )

        DaySelector(selected = sheet.days, onToggle = { sink(OnboardingEvent.ToggleFixedDay(it)) })

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            FtPrimaryButton("Done", onClick = close, modifier = Modifier.fillMaxWidth())
            FtTextButton(
                text = "Remove",
                onClick = { sink(OnboardingEvent.RemoveFixedItem) },
                modifier = Modifier.fillMaxWidth().bleed(bottom = 12.dp),
            )
        }
    }
}
