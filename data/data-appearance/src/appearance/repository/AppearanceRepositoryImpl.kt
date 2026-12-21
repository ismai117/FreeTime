package appearance.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import appearance.model.ThemeMode
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private val THEME_MODE = stringPreferencesKey("theme_mode")

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
internal class AppearanceRepositoryImpl(
    private val dataStore: DataStore<Preferences>,
    private val scope: CoroutineScope,
) : AppearanceRepository {
    override val themeMode: StateFlow<ThemeMode?> = dataStore.data
        .map { preferences -> ThemeMode.entries.firstOrNull { it.name == preferences[THEME_MODE] } ?: ThemeMode.SYSTEM }
        .stateIn(scope, SharingStarted.Eagerly, null)

    override fun setThemeMode(mode: ThemeMode) {
        scope.launch { dataStore.edit { it[THEME_MODE] = mode.name } }
    }
}
