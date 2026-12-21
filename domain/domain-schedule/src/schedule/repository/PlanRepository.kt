package schedule.repository

import kotlinx.coroutines.flow.StateFlow
import schedule.model.Plan

interface PlanRepository {
    val plans: StateFlow<List<Plan>>

    fun update(transform: (List<Plan>) -> List<Plan>)

    fun newId(): Long
}
