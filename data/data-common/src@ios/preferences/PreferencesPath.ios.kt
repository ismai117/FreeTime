package preferences

import di.PlatformContext
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask

internal actual fun preferencesPath(platformContext: PlatformContext): String =
    "${documentsDirectory()}/$PREFERENCES_FILE_NAME"

fun documentsDirectory(): String {
    val documents = NSSearchPathForDirectoriesInDomains(
        NSDocumentDirectory,
        NSUserDomainMask,
        true,
    ).firstOrNull() as? String
    return checkNotNull(documents) { "Unable to find the iOS documents directory" }
}
