package org.freetime.testfixtures

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import settings.model.ThemeMode
import settings.repository.SettingsRepository

class FakeSettingsRepository(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    planForMeEnabled: Boolean = false,
) : SettingsRepository {
    private val _themeMode = MutableStateFlow<ThemeMode?>(themeMode)
    override val themeMode: StateFlow<ThemeMode?> = _themeMode

    private val _planForMeEnabled = MutableStateFlow<Boolean?>(planForMeEnabled)
    override val planForMeEnabled: StateFlow<Boolean?> = _planForMeEnabled

    override fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
    }

    override fun setPlanForMeEnabled(enabled: Boolean) {
        _planForMeEnabled.value = enabled
    }
}
