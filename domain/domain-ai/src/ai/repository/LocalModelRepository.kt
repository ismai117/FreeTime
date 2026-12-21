package ai.repository

import ai.model.ModelInfo
import ai.model.ModelState
import kotlinx.coroutines.flow.StateFlow

interface LocalModelRepository {
    // The model that suits this phone.
    val model: ModelInfo

    val state: StateFlow<ModelState>

    // Starts downloading the model, carrying on from an earlier download if one was interrupted.
    fun download()

    fun cancelDownload()

    // Stops the model and deletes it from the phone.
    fun remove()

    // Loads the model ahead of time so the first answer is quicker. False when there is no usable model.
    suspend fun prepare(): Boolean

    // Null when there is no model, it failed to load, or it gave no answer.
    suspend fun generateJson(systemPrompt: String, userPrompt: String, jsonSchema: String): String?
}
