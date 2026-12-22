package org.freetime.testfixtures

import ai.model.ModelInfo
import ai.model.ModelState
import ai.repository.LocalModelRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FakeLocalModelRepository(
    override val model: ModelInfo = ModelInfo(name = "Gemma 4 E2B", sizeBytes = 2_841_481_184),
    state: ModelState = ModelState.Missing,
) : LocalModelRepository {
    val stateFlow = MutableStateFlow(state)
    override val state: StateFlow<ModelState> = stateFlow

    var downloads = 0
        private set
    var cancels = 0
        private set
    var removes = 0
        private set
    var prepares = 0
        private set

    override fun download() {
        downloads++
        stateFlow.value = ModelState.Downloading(0, model.sizeBytes)
    }

    override fun cancelDownload() {
        cancels++
        stateFlow.value = ModelState.Missing
    }

    override fun remove() {
        removes++
        stateFlow.value = ModelState.Missing
    }

    override suspend fun prepare(): Boolean {
        prepares++
        return false
    }

    // No model in tests, so the goal is always read the old way.
    override suspend fun generateJson(systemPrompt: String, userPrompt: String, jsonSchema: String): String? = null
}
