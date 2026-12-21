package org.freetime.core.screenkeys

import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.serialization.CircuitSerializable
import dev.zacsweers.metro.AppScope

@CircuitSerializable(AppScope::class)
data class OnboardingScreenKey(
    val step: Int = 1,
    val fromSettings: Boolean = false,
) : Screen
