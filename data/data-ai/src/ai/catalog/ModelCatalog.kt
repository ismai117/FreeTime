package ai.catalog

import ai.model.ModelInfo

internal data class CatalogModel(val info: ModelInfo, val url: String)

// Both were tested on the sentences people type into Plan for me. Gemma 4 E2B was the most
// accurate, but the app needs about 4.5 GB of memory while it runs, so smaller phones get Qwen 3.5 2B.
// The links point at a fixed revision so the file can't change under the app.
internal val GEMMA_4_E2B = CatalogModel(
    info = ModelInfo(name = "Gemma 4 E2B", sizeBytes = 2_841_481_184),
    url = "https://huggingface.co/ggml-org/gemma-4-E2B-it-GGUF/resolve/" +
        "2a8538c2e2d4687953a86c422c7c623cfd022880/gemma-4-E2B-it-Q4_0.gguf",
)

internal val QWEN_3_5_2B = CatalogModel(
    info = ModelInfo(name = "Qwen 3.5 2B", sizeBytes = 1_280_835_840),
    url = "https://huggingface.co/unsloth/Qwen3.5-2B-GGUF/resolve/" +
        "f6d5376be1edb4d416d56da11e5397a961aca8ae/Qwen3.5-2B-Q4_K_M.gguf",
)

// Phones sold as 8 GB report a little less than that, so the line sits at 7 GiB.
private const val BIG_PHONE_BYTES = 7L * 1024 * 1024 * 1024

internal fun modelFor(totalMemoryBytes: Long): CatalogModel =
    if (totalMemoryBytes >= BIG_PHONE_BYTES) GEMMA_4_E2B else QWEN_3_5_2B
