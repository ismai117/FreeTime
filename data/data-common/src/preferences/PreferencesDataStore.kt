package preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import di.PlatformContext
import okio.Path.Companion.toPath

internal const val PREFERENCES_FILE_NAME = "freetime.preferences_pb"

internal expect fun preferencesPath(platformContext: PlatformContext): String

internal fun createPreferencesDataStore(platformContext: PlatformContext): DataStore<Preferences> =
    PreferenceDataStoreFactory.createWithPath { preferencesPath(platformContext).toPath() }
