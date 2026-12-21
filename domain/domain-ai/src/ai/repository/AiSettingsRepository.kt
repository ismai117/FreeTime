package ai.repository

import kotlinx.coroutines.flow.StateFlow

interface AiSettingsRepository {
    // Null until it has been read from disk.
    val planForMeEnabled: StateFlow<Boolean?>

    fun setPlanForMeEnabled(enabled: Boolean)
}
