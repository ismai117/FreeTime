package preferences

import java.io.File

// Where FreeTime keeps its data on a computer: the per-user app data folder, so it isn't wiped like
// a temp folder and isn't mixed in with the user's documents.
fun appDataDirectory(): String {
    val home = System.getProperty("user.home")
    val os = System.getProperty("os.name").lowercase()
    val base = when {
        "mac" in os -> File(home, "Library/Application Support")
        "win" in os -> File(System.getenv("APPDATA") ?: File(home, "AppData/Roaming").path)
        else -> File(System.getenv("XDG_DATA_HOME") ?: File(home, ".local/share").path)
    }
    return File(base, "FreeTime").apply { mkdirs() }.absolutePath
}
