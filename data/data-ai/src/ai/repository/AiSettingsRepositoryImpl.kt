package ai.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private val PLAN_FOR_ME_ENABLED = booleanPreferencesKey("plan_for_me_enabled")

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
internal class AiSettingsRepositoryImpl(
    private val dataStore: DataStore<Preferences>,
    private val scope: CoroutineScope,
) : AiSettingsRepository {
    override val planForMeEnabled: StateFlow<Boolean?> = dataStore.data
        .map { it[PLAN_FOR_ME_ENABLED] ?: true }
        .stateIn(scope, SharingStarted.Eagerly, null)

    override fun setPlanForMeEnabled(enabled: Boolean) {
        scope.launch { dataStore.edit { it[PLAN_FOR_ME_ENABLED] = enabled } }
    }
}
