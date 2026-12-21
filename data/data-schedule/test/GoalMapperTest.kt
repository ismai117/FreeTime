package schedule.mapper

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import schedule.model.Goal

class GoalMapperTest {
    private fun json(activity: String, times: Any? = null, minutes: Any? = null, hours: Any? = null) =
        """{"activity":"$activity","timesPerWeek":$times,"minutesEach":$minutes,"hoursPerWeek":$hours}"""

    @Test
    fun `uses what was said`() {
        assertEquals(Goal("Muay Thai", 3, 60, byHours = false), json("Muay Thai", times = 3).toGoal())
        assertEquals(Goal("Gym", 2, 90, byHours = false), json("Gym", times = 2, minutes = 90).toGoal())
    }

    @Test
    fun `fills in what was not said`() {
        assertEquals(Goal("Swim", 2, 60, byHours = false), json("Swim").toGoal())
    }

    @Test
    fun `splits hours a week into sessions of about an hour`() {
        assertEquals(Goal("Coding", 3, 60, byHours = true), json("Coding", hours = 3).toGoal())
        assertEquals(Goal("Reading", 2, 45, byHours = true), json("Reading", hours = 1.5).toGoal())
        assertEquals(Goal("Painting", 2, 120, byHours = true), json("Painting", times = 2, hours = 4).toGoal())
    }

    @Test
    fun `how often and how long win over a total`() {
        assertEquals(Goal("Gym", 2, 90, byHours = false), json("Gym", times = 2, minutes = 90, hours = 2).toGoal())
    }

    @Test
    fun `keeps sessions and length in range`() {
        assertEquals(Goal("Run", 5, 30, byHours = false), json("Run", times = 9, minutes = 7).toGoal())
        assertEquals(Goal("Run", 2, 60, byHours = false), json("Run", times = 0, minutes = -5).toGoal())
        assertEquals(Goal("Study", 5, 150, byHours = true), json("Study", hours = 100).toGoal())
    }

    @Test
    fun `rounds the length to the nearest quarter hour`() {
        assertEquals(45, json("Run", times = 4, minutes = 40).toGoal()?.duration)
    }

    @Test
    fun `tidies the name`() {
        assertEquals("See friends", json("  \\\"see   friends.\\\"  ", times = 1).toGoal()?.name)
        assertEquals(40, json("a".repeat(300)).toGoal()?.name?.length)
    }

    @Test
    fun `gives up on an empty or broken answer`() {
        assertNull("".toGoal())
        assertNull("not json".toGoal())
        assertNull("""["Gym"]""".toGoal())
        assertNull(json("").toGoal())
        assertNull(json("123 !!").toGoal())
        assertNull(json("null").toGoal())
        assertNull(json("Unknown").toGoal())
        assertNull("""{"activity":{"a":1},"timesPerWeek":2}""".toGoal())
    }
}
