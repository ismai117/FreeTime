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
import org.freetime.database.schedule.PlanDao
import schedule.mapper.toEntity
import schedule.mapper.toPlan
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
