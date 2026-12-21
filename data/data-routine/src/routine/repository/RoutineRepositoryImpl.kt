package routine.repository

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import routine.model.Routine

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
internal class RoutineRepositoryImpl : RoutineRepository {
    private val state = MutableStateFlow(Routine())
    private var lastId = state.value.fixed.maxOfOrNull { it.id } ?: 0L

    override val routine: StateFlow<Routine> = state.asStateFlow()

    override fun update(transform: (Routine) -> Routine) = state.update(transform)

    override fun newFixedId(): Long = ++lastId
}
