package org.freetime.ui.schedule.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.freetime.designsystem.FtBottomSheet
import org.freetime.designsystem.FtChip
import org.freetime.designsystem.FtChipRow
import org.freetime.designsystem.FtIconButton
import org.freetime.designsystem.FtIcons
import org.freetime.designsystem.FtPrimaryButton
import org.freetime.designsystem.FtSwitch
import org.freetime.designsystem.FtText
import org.freetime.designsystem.FtTextButton
import org.freetime.designsystem.FtTextField
import org.freetime.designsystem.FtTheme
import org.freetime.designsystem.FtTimeRangePicker
import org.freetime.designsystem.bleed
import org.freetime.ui.schedule.ScheduleEvent
import org.freetime.ui.schedule.ScheduleOverlay

@Composable
fun PlanSheet(
    sheet: ScheduleOverlay.PlanSheet,
    sink: (ScheduleEvent) -> Unit,
) {
    FtBottomSheet(onDismiss = { sink(ScheduleEvent.Close) }) { PlanSheetContent(sheet, sink) }
}

// Shown in a bottom sheet on phones and in the side panel on wide windows.
@Composable
fun ColumnScope.PlanSheetContent(
    sheet: ScheduleOverlay.PlanSheet,
    sink: (ScheduleEvent) -> Unit,
) {
    val colors = FtTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FtTextField(
                value = sheet.name,
                onValueChange = { sink(ScheduleEvent.DraftNameChanged(it)) },
                placeholder = "What will you do?",
                style = FtTheme.typography.title,
                modifier = Modifier.weight(1f).height(48.dp),
            )
            FtIconButton(
                FtIcons.Close,
                "Close",
                onClick = { sink(ScheduleEvent.Close) },
                modifier = Modifier.bleed(end = 12.dp),
            )
        }
        FtChipRow {
            sheet.ideas.forEach { idea ->
                FtChip(
                    text = idea,
                    selected = idea == sheet.name.trim(),
                    onClick = { sink(ScheduleEvent.DraftNameChanged(idea)) },
                )
            }
        }
    }

    FtTimeRangePicker(
        startLabel = "From",
        endLabel = "To",
        start = sheet.start,
        end = sheet.end,
        active = sheet.activeField,
        onFieldClick = { sink(ScheduleEvent.SelectDraftField(it)) },
        onTimeChange = { field, minutes -> sink(ScheduleEvent.ChangeDraftTime(field, minutes)) },
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .bleed(top = 4.dp, bottom = 4.dp)
            .pointerHoverIcon(PointerIcon.Hand)
            .toggleable(
                value = sheet.weekly,
                role = Role.Switch,
                interactionSource = null,
                indication = null,
                onValueChange = { sink(ScheduleEvent.ToggleWeekly) },
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FtText(sheet.repeatLabel)
        FtSwitch(checked = sheet.weekly)
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        sheet.clash?.let {
            FtText(
                text = it,
                style = FtTheme.typography.label,
                color = colors.muted,
                modifier = Modifier
                    .padding(bottom = 4.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
        FtPrimaryButton(sheet.saveLabel, onClick = {
            sink(ScheduleEvent.SaveDraft)
        }, modifier = Modifier.fillMaxWidth())
        if (sheet.editing) {
            FtSecondaryButton(
                text = "Can't make it, find another time",
                onClick = { sink(ScheduleEvent.CantMakeIt) },
                modifier = Modifier.fillMaxWidth(),
            )
            FtTextButton("Remove", onClick = {
                sink(ScheduleEvent.RemoveDraft)
            }, modifier = Modifier.fillMaxWidth())
        }
    }
}
