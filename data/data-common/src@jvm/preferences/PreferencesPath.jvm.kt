package preferences

import di.PlatformContext
import java.io.File

internal actual fun preferencesPath(platformContext: PlatformContext): String =
    File(appDataDirectory(), PREFERENCES_FILE_NAME).absolutePath
