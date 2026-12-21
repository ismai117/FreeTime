package org.freetime

import com.slack.circuit.foundation.Circuit
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import di.PlatformContext

@DependencyGraph(AppScope::class)
interface AppGraph {
    val app: App
    val circuit: Circuit

    @DependencyGraph.Factory
    fun interface Factory {
        fun create(@Provides platformContext: PlatformContext): AppGraph
    }
}
