package ai.file

import com.sun.management.OperatingSystemMXBean
import di.PlatformContext
import preferences.appDataDirectory
import java.io.File
import java.lang.management.ManagementFactory

internal actual fun modelDirectory(platformContext: PlatformContext): String = appDataDirectory()

internal actual fun freeSpaceBytes(directory: String): Long = File(directory).usableSpace

internal actual fun totalMemoryBytes(platformContext: PlatformContext): Long =
    (ManagementFactory.getOperatingSystemMXBean() as OperatingSystemMXBean).totalMemorySize

// A computer's own backups are the user's choice; nothing to opt out of here.
internal actual fun excludeFromBackup(path: String) = Unit
