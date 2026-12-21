package routine.model

data class TimeRange(val start: Int, val end: Int) {
    val duration: Int get() = end - start

    fun withStart(value: Int, keepDuration: Boolean): TimeRange =
        TimeRange(value, if (end > value && !keepDuration) end else minOf(1440, value + duration))

    fun withEnd(value: Int): TimeRange {
        val e = if (value == 0) 1440 else value
        return TimeRange(if (e > start) start else maxOf(0, e - duration), e)
    }
}

fun Routine.withBedtime(value: Int): Routine {
    val bed = if (value < 720) value + 1440 else value
    return copy(bedtime = bed, wake = if (wake + 1440 - bed < 60) (bed + 480) % 1440 else wake)
}

fun Routine.withWake(value: Int): Routine =
    copy(wake = value, bedtime = if (value + 1440 - bedtime < 60) value + 960 else bedtime)
