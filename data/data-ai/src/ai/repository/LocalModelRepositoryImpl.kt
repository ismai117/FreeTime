package ai.repository

import ai.file.fileExists
import ai.file.modelPath
import ai.model.ModelState
import com.llamatik.core.platform.LlamaBridge
import di.PlatformContext
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
internal class LocalModelRepositoryImpl(
    platformContext: PlatformContext,
) : LocalModelRepository {
    private val path = modelPath(platformContext)

    // LlamaBridge has one shared model and can't answer two requests at once.
    private val lock = Mutex()

    private val _state = MutableStateFlow(if (fileExists(path)) ModelState.AVAILABLE else ModelState.MISSING)
    override val state: StateFlow<ModelState> = _state.asStateFlow()

    override suspend fun prepare(): Boolean = lock.withLock {
        withContext(Dispatchers.IO) { ensureLoaded() }
    }

    override suspend fun generateJson(systemPrompt: String, userPrompt: String, jsonSchema: String): String? =
        lock.withLock {
            if (!withContext(Dispatchers.IO) { ensureLoaded() }) return@withLock null
            // The native call blocks, so it runs on its own and we wait for it. If we are cancelled we
            // stop the model, and coroutineScope keeps the lock until it has actually stopped.
            coroutineScope {
                val answer = async(Dispatchers.IO) {
                    LlamaBridge.generateJsonWithContext(systemPrompt, "", userPrompt, jsonSchema)
                }
                try {
                    answer.await().ifBlank { null }
                } catch (e: CancellationException) {
                    LlamaBridge.nativeCancelGenerate()
                    throw e
                }
            }
        }

    private fun ensureLoaded(): Boolean {
        when (_state.value) {
            ModelState.READY -> return true
            ModelState.FAILED -> return false
            else -> Unit
        }
        if (!fileExists(path)) {
            _state.value = ModelState.MISSING
            return false
        }
        _state.value = ModelState.LOADING
        LlamaBridge.updateGenerateParams(
            temperature = 0.1f,
            maxTokens = 96,
            topP = 0.9f,
            topK = 40,
            repeatPenalty = 1.1f,
            contextLength = 2048,
            numThreads = 4,
            useMmap = true,
            flashAttention = false,
            batchSize = 512,
        )
        val loaded = LlamaBridge.initGenerateModel(path)
        _state.value = if (loaded) ModelState.READY else ModelState.FAILED
        return loaded
    }
}
