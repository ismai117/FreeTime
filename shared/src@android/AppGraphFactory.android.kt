package org.freetime

import android.content.Context
import dev.zacsweers.metro.createGraphFactory

fun createAppGraph(context: Context): AppGraph =
    createGraphFactory<AppGraph.Factory>().create(context.applicationContext)
