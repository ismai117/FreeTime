package ai.model

sealed interface ModelState {
    // Not on the phone.
    data object Missing : ModelState

    data class Downloading(val downloadedBytes: Long, val totalBytes: Long) : ModelState

    // A download was interrupted, for example by closing the app. Downloading again carries on.
    data class Paused(val downloadedBytes: Long, val totalBytes: Long) : ModelState

    // On the phone, not loaded yet.
    data object Available : ModelState

    data object Loading : ModelState

    data object Ready : ModelState

    data class Failed(val problem: ModelProblem) : ModelState
}

enum class ModelProblem { NOT_ENOUGH_SPACE, DOWNLOAD_FAILED, CANT_LOAD }
