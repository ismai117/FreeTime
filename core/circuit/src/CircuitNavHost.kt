package org.freetime.core.circuit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.slack.circuit.foundation.Circuit
import com.slack.circuit.foundation.CircuitCompositionLocals
import com.slack.circuit.foundation.NavigableCircuitContent
import com.slack.circuit.foundation.navstack.rememberSaveableNavStack
import com.slack.circuit.foundation.rememberCircuitNavigator
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuitx.gesturenavigation.GestureNavigationDecorationFactory

/**
 * Shows the screen at the top of the back stack, starting from [root].
 *
 * Going back uses the platform gesture: swipe from the edge on iOS, predictive back on Android.
 */
@Composable
fun CircuitNavHost(
    circuit: Circuit,
    root: Screen,
    modifier: Modifier = Modifier,
) {
    CircuitCompositionLocals(circuit) {
        val navStack = rememberSaveableNavStack(root)
        val navigator = rememberCircuitNavigator(navStack) {}
        NavigableCircuitContent(
            navigator = navigator,
            navStack = navStack,
            modifier = modifier,
            decoratorFactory = remember { GestureNavigationDecorationFactory() },
        )
    }
}
