package org.freetime.database

import di.PlatformContext

internal actual fun databasePath(platformContext: PlatformContext): String =
    platformContext.getDatabasePath(DATABASE_FILE_NAME).absolutePath
