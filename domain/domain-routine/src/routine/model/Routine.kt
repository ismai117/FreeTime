package routine.model

import kotlinx.datetime.LocalDate

data class Routine(
    val work: WorkHours = WorkHours(),
    val bedtime: Int = 22 * 60,
    val wake: Int = 6 * 60,
    val getReady: Int = 60,
    val fixed: List<FixedItem> =
        listOf(FixedItem(id = 1, name = "Gym", start = 7 * 60, duration = 90, days = WEEKDAYS)),
    val ideas: List<String> = listOf("Muay Thai", "Learn something", "Read", "See friends"),
    val customIdeas: List<String> = emptyList(),
    val setupDone: Boolean = false,
) {
    val allIdeas: List<String> get() = SUGGESTED_IDEAS + customIdeas

    companion object {
        val SUGGESTED_IDEAS = listOf(
            "Muay Thai",
            "Learn something",
            "Read",
            "See friends",
            "Cook",
            "Go for a walk",
            "Swim",
            "Do nothing",
        )

        val SUGGESTED_FIXED = listOf("Commute", "Dinner", "Study", "Family time")
    }
}

val WEEKDAYS: Set<Int> = setOf(0, 1, 2, 3, 4)

data class WorkHours(
    val start: Int = 9 * 60,
    val end: Int = 17 * 60,
    val days: Set<Int> = WEEKDAYS,
)

data class FixedItem(
    val id: Long,
    val name: String,
    val start: Int,
    val duration: Int,
    val days: Set<Int>,
) {
    val end: Int get() = start + duration
}

val LocalDate.weekday: Int get() = dayOfWeek.ordinal
