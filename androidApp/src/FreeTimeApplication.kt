package org.freetime

import android.app.Application

class FreeTimeApplication : Application() {
    val appGraph: AppGraph by lazy { createAppGraph(this) }
}
