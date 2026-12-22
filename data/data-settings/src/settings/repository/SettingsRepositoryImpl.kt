package settings.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import settings.model.ThemeMode

// The same keys as before the move to this module, so saved settings carry over.
private val THEME_MODE = stringPreferencesKey("theme_mode")
private val PLAN_FOR_ME_ENABLED = booleanPreferencesKey("plan_for_me_enabled")

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
internal class SettingsRepositoryImpl(
    private val dataStore: DataStore<Preferences>,
    private val scope: CoroutineScope,
) : SettingsRepository {
    override val themeMode: StateFlow<ThemeMode?> = dataStore.data
        .map { preferences -> ThemeMode.entries.firstOrNull { it.name == preferences[THEME_MODE] } ?: ThemeMode.SYSTEM }
        .stateIn(scope, SharingStarted.Eagerly, null)

    override val planForMeEnabled: StateFlow<Boolean?> = dataStore.data
        .map { it[PLAN_FOR_ME_ENABLED] ?: false }
        .stateIn(scope, SharingStarted.Eagerly, null)

    override fun setThemeMode(mode: ThemeMode) {
        scope.launch { dataStore.edit { it[THEME_MODE] = mode.name } }
    }

    override fun setPlanForMeEnabled(enabled: Boolean) {
        scope.launch { dataStore.edit { it[PLAN_FOR_ME_ENABLED] = enabled } }
    }
}
