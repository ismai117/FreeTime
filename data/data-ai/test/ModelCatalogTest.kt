package ai.catalog

import kotlin.test.Test
import kotlin.test.assertEquals

class ModelCatalogTest {
    private val gib = 1024L * 1024 * 1024

    @Test
    fun `phones with 8 GB get the more accurate model`() {
        assertEquals(GEMMA_4_E2B, modelFor(7_600_000_000))
        assertEquals(GEMMA_4_E2B, modelFor(12 * gib))
    }

    @Test
    fun `smaller phones get the lighter model`() {
        assertEquals(QWEN_3_5_2B, modelFor(6 * gib))
        assertEquals(QWEN_3_5_2B, modelFor(4 * gib))
    }
}
