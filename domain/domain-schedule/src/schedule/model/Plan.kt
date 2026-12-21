package schedule.model

import kotlinx.datetime.LocalDate
import routine.model.weekday

data class Plan(
    val id: Long,
    val name: String,
    val start: Int,
    val duration: Int,
    val weekday: Int?,
    val date: LocalDate,
    val skipped: Set<LocalDate> = emptySet(),
) {
    val end: Int get() = start + duration
    val isWeekly: Boolean get() = weekday != null

    fun happensOn(day: LocalDate): Boolean =
        if (weekday != null) weekday == day.weekday && day >= date && day !in skipped else day == date
}

const val NEW_PLAN_ID = 0L

fun List<Plan>.on(date: LocalDate): List<Plan> = filter { it.happensOn(date) }
