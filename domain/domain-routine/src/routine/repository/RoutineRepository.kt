package routine.repository

import kotlinx.coroutines.flow.StateFlow
import routine.model.Routine

interface RoutineRepository {
    val routine: StateFlow<Routine>

    fun update(transform: (Routine) -> Routine)

    fun newFixedId(): Long
}
