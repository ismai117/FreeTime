package ai.repository

import ai.catalog.modelFor
import ai.file.MODEL_FILE
import ai.file.deleteFile
import ai.file.excludeFromBackup
import ai.file.fileExists
import ai.file.fileSize
import ai.file.freeSpaceBytes
import ai.file.isGguf
import ai.file.modelDirectory
import ai.file.moveFile
import ai.file.totalMemoryBytes
import ai.model.ModelInfo
import ai.model.ModelProblem
import ai.model.ModelState
import com.llamatik.core.platform.LlamaBridge
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import di.PlatformContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import network.download.FileDownloader

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
internal class LocalModelRepositoryImpl(
    platformContext: PlatformContext,
    private val downloader: FileDownloader,
    private val scope: CoroutineScope,
) : LocalModelRepository {
    private val directory = modelDirectory(platformContext)
    private val path = "$directory/$MODEL_FILE"
    private val partPath = "$path.part"
    private val catalogModel = modelFor(totalMemoryBytes(platformContext))

    override val model: ModelInfo = catalogModel.info

    // LlamaBridge has one shared model and can't answer two requests at once.
    private val lock = Mutex()
    private var loaded = false
    private var downloadJob: Job? = null

    private val _state = MutableStateFlow(
        when {
            fileExists(path) -> ModelState.Available
            fileExists(partPath) -> ModelState.Paused(fileSize(partPath), model.sizeBytes)
            else -> ModelState.Missing
        },
    )
    override val state: StateFlow<ModelState> = _state.asStateFlow()

    override fun download() {
        if (downloadJob?.isActive == true || fileExists(path)) return
        downloadJob = scope.launch(Dispatchers.IO) {
            val have = fileSize(partPath)
            if (freeSpaceBytes(directory) < model.sizeBytes - have + SPACE_TO_SPARE) {
                _state.value = ModelState.Failed(ModelProblem.NOT_ENOUGH_SPACE)
                return@launch
            }
            _state.value = ModelState.Downloading(have, model.sizeBytes)
            try {
                var shown = 0L
                val total = downloader.download(catalogModel.url, partPath) { done, total ->
                    if (done - shown >= PROGRESS_STEP || done == total) {
                        shown = done
                        _state.value = ModelState.Downloading(done, total)
                    }
                }
                if (fileSize(partPath) != total || !isGguf(partPath)) {
                    deleteFile(partPath)
                    _state.value = ModelState.Failed(ModelProblem.DOWNLOAD_FAILED)
                    return@launch
                }
                moveFile(partPath, path)
                excludeFromBackup(path)
                _state.value = ModelState.Available
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // The part already downloaded is kept, so trying again carries on from there.
                _state.value = ModelState.Failed(ModelProblem.DOWNLOAD_FAILED)
            }
        }
    }

    override fun cancelDownload() {
        scope.launch(Dispatchers.IO) {
            downloadJob?.cancelAndJoin()
            deleteFile(partPath)
            _state.value = ModelState.Missing
        }
    }

    override fun remove() {
        scope.launch(Dispatchers.IO) {
            downloadJob?.cancelAndJoin()
            // Waits for any answer in progress, then frees the model before deleting its file.
            lock.withLock {
                if (loaded) {
                    LlamaBridge.shutdown()
                    loaded = false
                }
                deleteFile(path)
                deleteFile(partPath)
                _state.value = ModelState.Missing
            }
        }
    }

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

    // Called with the lock held.
    private fun ensureLoaded(): Boolean {
        if (loaded) return true
        if (_state.value == ModelState.Failed(ModelProblem.CANT_LOAD)) return false
        if (!fileExists(path)) return false
        _state.value = ModelState.Loading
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
        loaded = LlamaBridge.initGenerateModel(path)
        _state.value = if (loaded) ModelState.Ready else ModelState.Failed(ModelProblem.CANT_LOAD)
        return loaded
    }
}

// Leaves room on the phone after the download, so it doesn't fill up completely.
private const val SPACE_TO_SPARE = 500L * 1024 * 1024

private const val PROGRESS_STEP = 4L * 1024 * 1024
