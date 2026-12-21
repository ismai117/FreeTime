package appearance.repository

import appearance.model.ThemeMode
import kotlinx.coroutines.flow.StateFlow

interface AppearanceRepository {
    // Null until it has been read from disk.
    val themeMode: StateFlow<ThemeMode?>

    fun setThemeMode(mode: ThemeMode)
}
