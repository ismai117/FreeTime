package routine.repository

import kotlinx.coroutines.flow.StateFlow
import routine.model.FixedItem
import routine.model.Routine

interface RoutineRepository {
    // Null until it has been read from disk.
    val routine: StateFlow<Routine?>

    // Updates run in order, even when called quickly one after another.
    fun update(transform: (Routine) -> Routine)

    suspend fun addFixedItem(item: FixedItem): Long
}
