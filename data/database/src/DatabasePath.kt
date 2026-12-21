package org.freetime.database

import di.PlatformContext

internal const val DATABASE_FILE_NAME = "freetime.db"

internal expect fun databasePath(platformContext: PlatformContext): String
