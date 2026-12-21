package org.freetime.ui.settings

import ai.model.ModelInfo
import ai.model.ModelProblem
import ai.model.ModelState
import kotlin.test.Test
import kotlin.test.assertEquals

class AiModelUiTest {
    private val gemma = ModelInfo("Gemma 4 E2B", 2_841_481_184)

    @Test
    fun `offers the download with its size`() {
        val ui = aiModelUi(gemma, ModelState.Missing)
        assertEquals(AiModelAction.DOWNLOAD, ui.action)
        assertEquals(true, "2.8 GB" in ui.status)
    }

    @Test
    fun `shows progress while downloading`() {
        val ui = aiModelUi(gemma, ModelState.Downloading(1_420_740_592, 2_841_481_184))
        assertEquals(AiModelAction.CANCEL, ui.action)
        assertEquals(0.5f, ui.progress)
        assertEquals("Downloading… 50% of 2.8 GB", ui.status)
    }

    @Test
    fun `offers to carry on an interrupted download`() {
        val ui = aiModelUi(gemma, ModelState.Paused(710_370_296, 2_841_481_184))
        assertEquals(AiModelAction.CONTINUE, ui.action)
        assertEquals("Download paused at 25% of 2.8 GB", ui.status)
    }

    @Test
    fun `can be removed once it is on the phone`() {
        listOf(ModelState.Available, ModelState.Loading, ModelState.Ready).forEach {
            assertEquals(AiModelAction.REMOVE, aiModelUi(gemma, it).action)
        }
    }

    @Test
    fun `says what went wrong`() {
        assertEquals(AiModelAction.TRY_AGAIN, aiModelUi(gemma, ModelState.Failed(ModelProblem.NOT_ENOUGH_SPACE)).action)
        assertEquals(AiModelAction.TRY_AGAIN, aiModelUi(gemma, ModelState.Failed(ModelProblem.DOWNLOAD_FAILED)).action)
        assertEquals(AiModelAction.REMOVE, aiModelUi(gemma, ModelState.Failed(ModelProblem.CANT_LOAD)).action)
    }

    @Test
    fun `rounds sizes to a tenth of a gigabyte`() {
        assertEquals("2.8 GB", gigabytes(2_841_481_184))
        assertEquals("1.3 GB", gigabytes(1_280_835_840))
        assertEquals("0.0 GB", gigabytes(0))
    }
}
