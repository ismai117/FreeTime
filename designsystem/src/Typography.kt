package org.freetime.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import org.freetime.designsystem.resources.Res
import org.freetime.designsystem.resources.geist_medium
import org.freetime.designsystem.resources.geist_regular
import org.freetime.designsystem.resources.geist_semibold
import org.jetbrains.compose.resources.Font

@Immutable
data class FtTypography(
    val displayLarge: TextStyle,
    val display: TextStyle,
    val title: TextStyle,
    val headline: TextStyle,
    val body: TextStyle,
    val bodyMedium: TextStyle,
    val label: TextStyle,
    val labelMedium: TextStyle,
    val caption: TextStyle,
)

@Composable
internal fun ftTypography(): FtTypography {
    val geist = FontFamily(
        Font(Res.font.geist_regular, FontWeight.Normal),
        Font(Res.font.geist_medium, FontWeight.Medium),
        Font(Res.font.geist_semibold, FontWeight.SemiBold),
    )
    fun style(size: Int, line: Int, weight: FontWeight, tracking: TextUnit = (-0.011).em) = TextStyle(
        fontFamily = geist,
        fontSize = size.sp,
        lineHeight = line.sp,
        fontWeight = weight,
        letterSpacing = tracking,
        fontFeatureSettings = "tnum",
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
    )
    return FtTypography(
        displayLarge = style(40, 48, FontWeight.SemiBold, (-0.035).em),
        display = style(28, 34, FontWeight.SemiBold, (-0.035).em),
        title = style(22, 28, FontWeight.SemiBold, (-0.025).em),
        headline = style(18, 24, FontWeight.SemiBold, (-0.02).em),
        body = style(16, 24, FontWeight.Normal),
        bodyMedium = style(16, 24, FontWeight.Medium),
        label = style(14, 20, FontWeight.Normal),
        labelMedium = style(14, 20, FontWeight.Medium),
        caption = style(12, 16, FontWeight.Medium),
    )
}
