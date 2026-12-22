package settings.repository

import kotlinx.coroutines.flow.StateFlow
import settings.model.ThemeMode

// The app's own preferences, as opposed to the user's routine and plans.
interface SettingsRepository {
    // Null until it has been read from disk.
    val themeMode: StateFlow<ThemeMode?>

    // Null until it has been read from disk.
    val planForMeEnabled: StateFlow<Boolean?>

    fun setThemeMode(mode: ThemeMode)

    fun setPlanForMeEnabled(enabled: Boolean)
}
