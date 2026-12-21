package di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import preferences.createPreferencesDataStore

@ContributesTo(AppScope::class)
@BindingContainer
object CommonDataGraph {
    @Provides
    @SingleIn(AppScope::class)
    fun providePreferences(platformContext: PlatformContext): DataStore<Preferences> =
        createPreferencesDataStore(platformContext)

    @Provides
    @SingleIn(AppScope::class)
    fun provideAppScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
}
