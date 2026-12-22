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
        // Narrow enough to show the phone layout, wide enough that nothing gets cut off.
        window.minimumSize = Dimension(360, 600)
        app()
    }
}
