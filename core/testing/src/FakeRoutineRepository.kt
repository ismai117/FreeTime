package org.freetime.core.testing

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import routine.model.FixedItem
import routine.model.Routine
import routine.repository.RoutineRepository

class FakeRoutineRepository(
    routine: Routine? = Routine(setupDone = true),
) : RoutineRepository {
    private val _routine = MutableStateFlow(routine)
    override val routine: StateFlow<Routine?> = _routine

    private var nextId = 100L

    override fun update(transform: (Routine) -> Routine) {
        _routine.value = transform(_routine.value ?: Routine())
    }

    override suspend fun addFixedItem(item: FixedItem): Long {
        val id = nextId++
        update { it.copy(fixed = it.fixed + item.copy(id = id)) }
        return id
    }
}
