package ai.file

import di.PlatformContext
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileSystemFreeSize
import platform.Foundation.NSNumber
import platform.Foundation.NSProcessInfo
import platform.Foundation.NSURL
import platform.Foundation.NSURLIsExcludedFromBackupKey
import platform.Foundation.NSUserDomainMask

@OptIn(ExperimentalForeignApi::class)
internal actual fun modelDirectory(platformContext: PlatformContext): String {
    val dir = NSFileManager.defaultManager.URLForDirectory(
        directory = NSApplicationSupportDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
    )
    return requireNotNull(dir?.path) { "No Application Support folder" }
}

@OptIn(ExperimentalForeignApi::class)
internal actual fun freeSpaceBytes(directory: String): Long {
    val attributes = NSFileManager.defaultManager.attributesOfFileSystemForPath(directory, error = null)
    return (attributes?.get(NSFileSystemFreeSize) as? NSNumber)?.longLongValue ?: 0L
}

internal actual fun totalMemoryBytes(platformContext: PlatformContext): Long =
    NSProcessInfo.processInfo.physicalMemory.toLong()

// Application Support is backed up by default, and a 2 GB model shouldn't be.
@OptIn(ExperimentalForeignApi::class)
internal actual fun excludeFromBackup(path: String) {
    NSURL.fileURLWithPath(path).setResourceValue(true, forKey = NSURLIsExcludedFromBackupKey, error = null)
}
