package schedule.repository

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ClipTest {
    @Test
    fun `leaves short text alone apart from spaces`() {
        assertEquals("swim twice a week", clip("  swim   twice a week "))
    }

    @Test
    fun `keeps the start and the end of long text`() {
        val long = "I " + "really ".repeat(80) + "want to swim twice a week"
        val clipped = clip(long)
        assertTrue(clipped.length <= 205)
        assertTrue(clipped.startsWith("I really"))
        assertTrue(clipped.endsWith("want to swim twice a week"))
    }
}
