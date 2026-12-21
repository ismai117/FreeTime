package routine.model

import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month

fun clock(minutes: Int): String {
    val m = ((minutes % 1440) + 1440) % 1440
    return "${(m / 60).toString().padStart(2, '0')}:${(m % 60).toString().padStart(2, '0')}"
}

fun duration(minutes: Int): String {
    val h = minutes / 60
    val r = minutes % 60
    return when {
        h > 0 && r > 0 -> "$h h $r min"
        h > 0 -> "$h h"
        else -> "$r min"
    }
}

val DAY_NAMES = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

val MONTH_NAMES = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December",
)

val LocalDate.dayName: String get() = DAY_NAMES[weekday]

val Month.displayName: String get() = MONTH_NAMES[ordinal]

fun describeDays(days: Set<Int>): String = when {
    days.size == 7 -> "Every day"
    days.size == 5 && 5 !in days && 6 !in days -> "Mon to Fri"
    days.isEmpty() -> "No days"
    else -> days.sorted().joinToString(", ") { DAY_NAMES[it].take(3) }
}
