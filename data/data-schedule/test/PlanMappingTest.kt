package schedule.repository

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.LocalDate
import schedule.model.Plan

class PlanMappingTest {
    @Test
    fun `a weekly plan with skipped days survives a round trip`() {
        val plan = Plan(
            id = 7,
            name = "Muay Thai",
            start = 18 * 60,
            duration = 90,
            weekday = 0,
            date = LocalDate(2026, 12, 21),
            skipped = setOf(LocalDate(2026, 12, 28), LocalDate(2027, 1, 4)),
        )
        assertEquals(plan, plan.toEntity().toPlan())
    }

    @Test
    fun `a one-off plan survives a round trip`() {
        val plan = Plan(3, "Read", 17 * 60, 60, weekday = null, date = LocalDate(2027, 2, 14))
        assertEquals(plan, plan.toEntity().toPlan())
    }
}
