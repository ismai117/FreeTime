package org.freetime.database

import di.PlatformContext
import preferences.documentsDirectory

internal actual fun databasePath(platformContext: PlatformContext): String =
    "${documentsDirectory()}/$DATABASE_FILE_NAME"
