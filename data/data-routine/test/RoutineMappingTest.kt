package routine.repository

import kotlin.test.Test
import kotlin.test.assertEquals
import routine.model.FixedItem
import routine.model.Routine
import routine.model.WorkHours

class RoutineMappingTest {
    @Test
    fun `days survive the bitmask`() {
        assertEquals(setOf(0, 2, 6), setOf(0, 2, 6).toBitmask().toDays())
        assertEquals(emptySet(), 0.toDays())
    }

    @Test
    fun `a routine survives a round trip`() {
        val routine = Routine(
            work = WorkHours(8 * 60, 16 * 60, setOf(1, 3)),
            bedtime = 23 * 60 + 1440,
            wake = 7 * 60,
            getReady = 30,
            fixed = listOf(FixedItem(4, "Dinner", 18 * 60, 60, setOf(0, 1, 2, 3, 4, 5, 6))),
            ideas = listOf("Read", "Paint, draw"),
            customIdeas = listOf("Paint, draw"),
            setupDone = true,
        )
        val fixed = routine.fixed.map { it.toEntity().toFixedItem() }
        assertEquals(routine, routine.toEntity().toRoutine(fixed))
    }

    @Test
    fun `no ideas stays empty`() {
        val routine = Routine(ideas = emptyList())
        assertEquals(emptyList(), routine.toEntity().toRoutine(routine.fixed).ideas)
    }
}
