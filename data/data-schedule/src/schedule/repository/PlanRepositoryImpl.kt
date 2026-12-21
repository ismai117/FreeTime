package schedule.repository

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import schedule.model.Plan

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
internal class PlanRepositoryImpl : PlanRepository {
    private val state = MutableStateFlow<List<Plan>>(emptyList())
    private var lastId = 0L

    override val plans: StateFlow<List<Plan>> = state.asStateFlow()

    override fun update(transform: (List<Plan>) -> List<Plan>) = state.update(transform)

    override fun newId(): Long = ++lastId
}
