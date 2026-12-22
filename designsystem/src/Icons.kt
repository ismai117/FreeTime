package org.freetime.designsystem

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.freetime.designsystem.resources.Res
import org.freetime.designsystem.resources.ic_arrow_back
import org.freetime.designsystem.resources.ic_chevron_down
import org.freetime.designsystem.resources.ic_chevron_left
import org.freetime.designsystem.resources.ic_chevron_right
import org.freetime.designsystem.resources.ic_close
import org.freetime.designsystem.resources.ic_plus
import org.freetime.designsystem.resources.ic_settings
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

enum class FtIcons(internal val resource: DrawableResource) {
    ArrowBack(Res.drawable.ic_arrow_back),
    ChevronDown(Res.drawable.ic_chevron_down),
    ChevronLeft(Res.drawable.ic_chevron_left),
    ChevronRight(Res.drawable.ic_chevron_right),
    Close(Res.drawable.ic_close),
    Plus(Res.drawable.ic_plus),
    Settings(Res.drawable.ic_settings),
}

@Composable
fun FtIcon(
    icon: FtIcons,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    tint: Color = FtTheme.colors.ink,
) {
    Image(
        painter = painterResource(icon.resource),
        contentDescription = null,
        modifier = modifier.size(size),
        colorFilter = ColorFilter.tint(tint),
    )
}

@Composable
fun FtIconButton(
    icon: FtIcons,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = FtTheme.colors.ink,
) {
    FtTooltip(contentDescription) {
        Box(
            modifier = modifier
                .size(44.dp)
                .pressable(onClick)
                .semantics { this.contentDescription = contentDescription },
            contentAlignment = Alignment.Center,
        ) {
            FtIcon(icon, tint = tint)
        }
    }
}
