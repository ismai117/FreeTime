package org.freetime.database

import di.PlatformContext
import preferences.appDataDirectory
import java.io.File

internal actual fun databasePath(platformContext: PlatformContext): String =
    File(appDataDirectory(), DATABASE_FILE_NAME).absolutePath
