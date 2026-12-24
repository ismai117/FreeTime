package org.freetime.testfixtures

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import settings.model.ThemeMode
import settings.repository.SettingsRepository

class FakeSettingsRepository(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
) : SettingsRepository {
    private val _themeMode = MutableStateFlow<ThemeMode?>(themeMode)
    override val themeMode: StateFlow<ThemeMode?> = _themeMode

    override fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
    }
}
