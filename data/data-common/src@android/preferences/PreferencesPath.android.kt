package preferences

import di.PlatformContext

internal actual fun preferencesPath(platformContext: PlatformContext): String =
    platformContext.filesDir.resolve(PREFERENCES_FILE_NAME).absolutePath
