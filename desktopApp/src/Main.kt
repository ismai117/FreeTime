package org.freetime.desktop

import androidx.compose.runtime.remember
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import org.freetime.createAppGraph
import java.awt.Dimension

fun main() = application {
    val app = remember { createAppGraph().app }
    Window(
        onCloseRequest = ::exitApplication,
        title = "FreeTime",
        state = rememberWindowState(size = DpSize(1100.dp, 760.dp)),
    ) {
        // Never narrower than the adaptive library's expanded width (840 dp), so the screens always
        // use their desktop layout.
        window.minimumSize = Dimension(900, 640)
        app()
    }
}
