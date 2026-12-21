package schedule.mapper

import kotlinx.datetime.LocalDate
import org.freetime.database.schedule.PlanEntity
import schedule.model.Plan

internal fun Plan.toEntity(): PlanEntity = PlanEntity(
    id = id,
    name = name,
    start = start,
    duration = duration,
    weekday = weekday,
    date = date.toEpochDays(),
    skipped = skipped.joinToString(",") { it.toEpochDays().toString() },
)

internal fun PlanEntity.toPlan(): Plan = Plan(
    id = id,
    name = name,
    start = start,
    duration = duration,
    weekday = weekday,
    date = LocalDate.fromEpochDays(date),
    skipped = if (skipped.isEmpty()) {
        emptySet()
    } else {
        skipped.split(",").map {
            LocalDate.fromEpochDays(it.toLong())
        }.toSet()
    },
)
