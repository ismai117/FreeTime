package routine.repository

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.freetime.database.routine.RoutineDao
import routine.mapper.toEntity
import routine.mapper.toFixedItem
import routine.mapper.toRoutine
import routine.model.FixedItem
import routine.model.Routine

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
internal class RoutineRepositoryImpl(
    private val dao: RoutineDao,
    private val scope: CoroutineScope,
) : RoutineRepository {
    // One write at a time, in the order they were asked for.
    private val writes = Dispatchers.Default.limitedParallelism(1)

    override val routine: StateFlow<Routine?> =
        combine(dao.observeRoutine().filterNotNull(), dao.observeFixedItems()) { routine, fixed ->
            routine.toRoutine(fixed.map { it.toFixedItem() })
        }
            .onStart { withContext(writes) { seedIfEmpty() } }
            .stateIn(scope, SharingStarted.Eagerly, null)

    override fun update(transform: (Routine) -> Routine) {
        scope.launch(writes) {
            val current = load()
            val updated = transform(current)
            dao.save(updated.toEntity(), updated.fixed.map { it.toEntity() })
        }
    }

    override suspend fun addFixedItem(item: FixedItem): Long =
        withContext(writes) { dao.insertFixedItem(item.copy(id = 0).toEntity()) }

    private suspend fun load(): Routine {
        val entity = dao.getRoutine() ?: return Routine()
        return entity.toRoutine(dao.getFixedItems().map { it.toFixedItem() })
    }

    // The first launch starts from the design's example answers.
    private suspend fun seedIfEmpty() {
        if (dao.getRoutine() != null) return
        val defaults = Routine()
        dao.save(defaults.toEntity(), defaults.fixed.map { it.copy(id = 0).toEntity() })
    }
}
