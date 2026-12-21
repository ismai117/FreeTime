package org.freetime

import dev.zacsweers.metro.createGraphFactory
import di.IosPlatformContext

fun createAppGraph(): AppGraph = createGraphFactory<AppGraph.Factory>().create(IosPlatformContext)
