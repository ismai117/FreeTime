package ai.file

import android.app.ActivityManager
import android.content.Context
import android.os.StatFs
import di.PlatformContext

internal actual fun modelDirectory(platformContext: PlatformContext): String =
    platformContext.noBackupFilesDir.absolutePath

internal actual fun freeSpaceBytes(directory: String): Long = StatFs(directory).availableBytes

internal actual fun totalMemoryBytes(platformContext: PlatformContext): Long {
    val manager = platformContext.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    return ActivityManager.MemoryInfo().also(manager::getMemoryInfo).totalMem
}

// noBackupFilesDir is never backed up.
internal actual fun excludeFromBackup(path: String) = Unit
