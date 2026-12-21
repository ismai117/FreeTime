package org.freetime

import com.slack.circuit.foundation.Circuit
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.createGraph

@DependencyGraph(AppScope::class)
interface AppGraph {
    val app: App
    val circuit: Circuit
}

fun createAppGraph(): AppGraph = createGraph<AppGraph>()
