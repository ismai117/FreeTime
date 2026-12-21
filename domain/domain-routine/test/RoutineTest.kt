package routine.model

import kotlin.test.Test
import kotlin.test.assertEquals

class RoutineTest {
    @Test
    fun `time ranges keep their order`() {
        assertEquals(TimeRange(600, 690), TimeRange(540, 630).withStart(600, keepDuration = true))
        assertEquals(TimeRange(600, 1020), TimeRange(540, 1020).withStart(600, keepDuration = false))
        assertEquals(TimeRange(450, 540), TimeRange(540, 630).withEnd(540))
    }

    @Test
    fun `sleep keeps at least an hour`() {
        val r = Routine(bedtime = 22 * 60, wake = 6 * 60).withBedtime(5 * 60 + 30)
        assertEquals(5 * 60 + 30 + 1440, r.bedtime)
        assertEquals((r.bedtime + 480) % 1440, r.wake)
    }

    @Test
    fun `formats times lengths and days`() {
        assertEquals("06:00", clock(360 + 1440))
        assertEquals("2 h 30 min", duration(150))
        assertEquals("45 min", duration(45))
        assertEquals("Mon to Fri", describeDays(WEEKDAYS))
        assertEquals("Mon, Wed", describeDays(setOf(2, 0)))
    }
}
