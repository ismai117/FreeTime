package org.freetime

import dev.zacsweers.metro.createGraphFactory
import di.JvmPlatformContext

fun createAppGraph(): AppGraph = createGraphFactory<AppGraph.Factory>().create(JvmPlatformContext)
