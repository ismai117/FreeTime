package ai.file

import di.PlatformContext
import java.io.File

internal actual fun modelPath(platformContext: PlatformContext): String =
    File(platformContext.noBackupFilesDir, MODEL_FILE).absolutePath

internal actual fun fileExists(path: String): Boolean = File(path).exists()
