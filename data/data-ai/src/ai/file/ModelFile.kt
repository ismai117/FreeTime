package ai.file

import di.PlatformContext

internal const val MODEL_FILE = "freetime-model.gguf"

internal expect fun modelPath(platformContext: PlatformContext): String

internal expect fun fileExists(path: String): Boolean
