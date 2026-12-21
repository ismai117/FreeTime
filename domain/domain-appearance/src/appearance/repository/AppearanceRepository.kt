package appearance.repository

import appearance.model.ThemeMode
import kotlinx.coroutines.flow.StateFlow

interface AppearanceRepository {
    val themeMode: StateFlow<ThemeMode?>

    fun setThemeMode(mode: ThemeMode)
}
