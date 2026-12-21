package org.freetime

import androidx.compose.ui.window.ComposeUIViewController

private val appGraph by lazy { createAppGraph() }

fun ViewController() = ComposeUIViewController { appGraph.app() }
