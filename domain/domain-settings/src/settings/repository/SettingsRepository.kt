package settings.repository

import kotlinx.coroutines.flow.StateFlow
import settings.model.ThemeMode

// The app's own preferences, as opposed to the user's routine and plans.
interface SettingsRepository {
    // Null until it has been read from disk.
    val themeMode: StateFlow<ThemeMode?>

    fun setThemeMode(mode: ThemeMode)
}
