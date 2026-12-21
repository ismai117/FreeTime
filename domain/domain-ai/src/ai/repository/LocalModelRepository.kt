package ai.repository

import ai.model.ModelState
import kotlinx.coroutines.flow.StateFlow

interface LocalModelRepository {
    val state: StateFlow<ModelState>

    // Loads the model ahead of time so the first answer is quicker. False when there is no usable model.
    suspend fun prepare(): Boolean

    // Null when there is no model, it failed to load, or it gave no answer.
    suspend fun generateJson(systemPrompt: String, userPrompt: String, jsonSchema: String): String?
}
