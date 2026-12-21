package ai.file

import di.PlatformContext
import kotlinx.io.buffered
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.readByteArray

internal const val MODEL_FILE = "freetime-model.gguf"

// Where the model lives: a folder that isn't backed up and that the system won't clear.
internal expect fun modelDirectory(platformContext: PlatformContext): String

internal expect fun freeSpaceBytes(directory: String): Long

internal expect fun totalMemoryBytes(platformContext: PlatformContext): Long

// Keeps a large file out of the phone's backups.
internal expect fun excludeFromBackup(path: String)

internal fun fileExists(path: String): Boolean = SystemFileSystem.exists(Path(path))

internal fun fileSize(path: String): Long = SystemFileSystem.metadataOrNull(Path(path))?.size ?: 0L

internal fun deleteFile(path: String) = SystemFileSystem.delete(Path(path), mustExist = false)

internal fun moveFile(from: String, to: String) = SystemFileSystem.atomicMove(Path(from), Path(to))

// Every GGUF model file starts with these four bytes.
internal fun isGguf(path: String): Boolean = runCatching {
    SystemFileSystem.source(Path(path)).buffered().use { it.readByteArray(4) }.decodeToString() == "GGUF"
}.getOrDefault(false)
