package routine.repository

import org.freetime.database.routine.FixedItemEntity
import org.freetime.database.routine.RoutineEntity
import routine.model.FixedItem
import routine.model.Routine
import routine.model.WorkHours

private const val LIST_SEPARATOR = "\u001F"

internal fun Set<Int>.toBitmask(): Int = fold(0) { mask, day -> mask or (1 shl day) }

internal fun Int.toDays(): Set<Int> = (0..6).filter { this and (1 shl it) != 0 }.toSet()

private fun List<String>.joined(): String = joinToString(LIST_SEPARATOR)

private fun String.split(): List<String> = if (isEmpty()) emptyList() else split(LIST_SEPARATOR)

internal fun Routine.toEntity(): RoutineEntity = RoutineEntity(
    workStart = work.start,
    workEnd = work.end,
    workDays = work.days.toBitmask(),
    bedtime = bedtime,
    wake = wake,
    getReady = getReady,
    ideas = ideas.joined(),
    customIdeas = customIdeas.joined(),
    setupDone = setupDone,
)

internal fun RoutineEntity.toRoutine(fixed: List<FixedItem>): Routine = Routine(
    work = WorkHours(workStart, workEnd, workDays.toDays()),
    bedtime = bedtime,
    wake = wake,
    getReady = getReady,
    fixed = fixed,
    ideas = ideas.split(),
    customIdeas = customIdeas.split(),
    setupDone = setupDone,
)

internal fun FixedItem.toEntity(): FixedItemEntity = FixedItemEntity(id, name, start, duration, days.toBitmask())

internal fun FixedItemEntity.toFixedItem(): FixedItem = FixedItem(id, name, start, duration, days.toDays())
