package schedule.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate
import routine.model.Routine
import routine.model.WorkHours

class ScheduleTest {
    private val monday = LocalDate(2026, 12, 21)

    private var lastId = 0L
    private val newId = { ++lastId }

    @Test
    fun `a workday has a free evening between work and sleep`() {
        val free = Week(Routine(), emptyList()).timeline(monday).filter { it.kind == SlotKind.Free }
        assertEquals(listOf(17 * 60 to 22 * 60), free.map { it.start to it.end })
    }

    @Test
    fun `short gaps are not free time`() {
        val week = Week(Routine(work = WorkHours(start = 8 * 60 + 40)), emptyList())
        assertTrue(week.timeline(monday).none { it.kind == SlotKind.Free && it.start < 9 * 60 })
    }

    @Test
    fun `a weekly plan repeats from its first day and skips moved days`() {
        val plan = Plan(1, "Read", 18 * 60, 60, weekday = 0, date = monday, skipped = setOf(LocalDate(2026, 12, 28)))
        assertTrue(plan.happensOn(monday))
        assertTrue(!plan.happensOn(LocalDate(2026, 12, 14)))
        assertTrue(!plan.happensOn(LocalDate(2026, 12, 28)))
        assertTrue(plan.happensOn(LocalDate(2027, 1, 4)))
    }

    @Test
    fun `reads a goal in plain words`() {
        assertEquals(Goal("Learn guitar", 3, 60), readGoal("Learn guitar, 3 hours a week"))
        assertEquals(Goal("Run", 3, 60), readGoal("Run 3 times a week"))
        assertEquals(Goal("Read", 2, 60), readGoal("Read twice a week"))
        assertEquals(Goal("Paint", 2, 60), readGoal("I want to paint"))
    }

    @Test
    fun `suggested sessions fit in free time`() {
        val week = Week(Routine(), emptyList())
        val proposal = week.propose("Learn guitar, 3 hours a week", monday)
        assertEquals(3, proposal.items.size)
        proposal.items.forEach { s ->
            val free = week.timeline(s.date).filter { it.kind == SlotKind.Free }
            assertTrue(free.any { it.start <= s.start && it.end >= s.end }, "$s is not in free time")
        }
    }

    @Test
    fun `moving a weekly plan only changes this week`() {
        val plan = Plan(1, "Muay Thai", 18 * 60, 90, weekday = 0, date = monday)
        val week = Week(Routine(), listOf(plan))
        val move = week.findMove(plan, monday, 0)
        val moved = week.plans.accept(move, newId)
        assertTrue(moved.on(monday).isEmpty())
        assertEquals(1, moved.on(move.items.single().date).size)
        assertEquals(1, moved.on(LocalDate(2026, 12, 28)).size)
    }
}
