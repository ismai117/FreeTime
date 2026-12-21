package schedule.repository

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import org.freetime.database.schedule.PlanDao
import org.freetime.database.schedule.PlanEntity
import schedule.model.Plan

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
internal class PlanRepositoryImpl(
    private val dao: PlanDao,
    private val scope: CoroutineScope,
) : PlanRepository {
    private val writes = Dispatchers.Default.limitedParallelism(1)

    override val plans: StateFlow<List<Plan>?> = dao.observeAll()
        .map { plans -> plans.map { it.toPlan() } }
        .stateIn(scope, SharingStarted.Eagerly, null)

    override fun update(transform: (List<Plan>) -> List<Plan>) {
        scope.launch(writes) {
            val current = dao.getAll().map { it.toPlan() }
            dao.replaceAll(transform(current).map { it.toEntity() })
        }
    }
}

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
    skipped = if (skipped.isEmpty()) emptySet() else skipped.split(",").map { LocalDate.fromEpochDays(it.toLong()) }.toSet(),
)
