package org.freetime.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class FtColors(
    val background: Color,
    val surface: Color,
    val track: Color,
    val busy: Color,
    val ink: Color,
    val muted: Color,
    val line: Color,
    val sleep: Color,
    val fixed: Color,
    val work: Color,
    val off: Color,
    val sun: Color,
    val tint: Color,
    val workBackground: Color,
    val workText: Color,
    val fixedBackground: Color,
    val fixedText: Color,
    val inverse: Color,
    val isDark: Boolean,
) {
    val onSun: Color get() = Ink

    companion object {
        val Ink = Color(0xFF16181D)

        val Scrim = Color(0x520C0D10)
    }
}

val LightColors = FtColors(
    background = Color(0xFFFFFFFF),
    surface = Color(0xFFFFFFFF),
    track = Color(0xFFF1F2F4),
    busy = Color(0xFFD5D9DF),
    ink = Color(0xFF16181D),
    muted = Color(0xFF626975),
    line = Color(0xFFE8EAED),
    sleep = Color(0xFFE3E6EA),
    fixed = Color(0xFF8CCDB9),
    work = Color(0xFFA3BDEB),
    off = Color(0xFF8D95A3),
    sun = Color(0xFFFFC83D),
    tint = Color(0xFFFFF6DE),
    workBackground = Color(0xFFE4ECFB),
    workText = Color(0xFF22375F),
    fixedBackground = Color(0xFFDBF2EA),
    fixedText = Color(0xFF14463A),
    inverse = Color(0xFFFFFFFF),
    isDark = false,
)

val DarkColors = FtColors(
    background = Color(0xFF101114),
    surface = Color(0xFF191B20),
    track = Color(0xFF24272E),
    busy = Color(0xFF4A505C),
    ink = Color(0xFFF1F2F4),
    muted = Color(0xFF9BA2AE),
    line = Color(0xFF25282F),
    sleep = Color(0xFF2B2F37),
    fixed = Color(0xFF4F9C87),
    work = Color(0xFF5B7DBB),
    off = Color(0xFF7A8291),
    sun = Color(0xFFFFC83D),
    tint = Color(0xFF2A2721),
    workBackground = Color(0xFF25344F),
    workText = Color(0xFFDCE7FB),
    fixedBackground = Color(0xFF1C3F36),
    fixedText = Color(0xFFCFF0E5),
    inverse = Color(0xFF16181D),
    isDark = true,
)

private val LocalColors = staticCompositionLocalOf { LightColors }
private val LocalTypography = staticCompositionLocalOf<FtTypography> { error("No FtTheme") }

@Composable
fun FtTheme(
    dark: Boolean,
    content: @Composable () -> Unit,
) {
    val colors = if (dark) DarkColors else LightColors
    SystemBarsAppearance(dark = dark)
    CompositionLocalProvider(
        LocalColors provides colors,
        LocalTypography provides ftTypography(),
        content = content,
    )
}

object FtTheme {
    val colors: FtColors
        @Composable @ReadOnlyComposable
        get() = LocalColors.current

    val typography: FtTypography
        @Composable @ReadOnlyComposable
        get() = LocalTypography.current
}

@Composable
expect fun SystemBarsAppearance(dark: Boolean)
