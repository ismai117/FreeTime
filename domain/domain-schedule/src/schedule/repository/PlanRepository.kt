package schedule.repository

import kotlinx.coroutines.flow.StateFlow
import schedule.model.Plan

interface PlanRepository {
    // Null until it has been read from disk.
    val plans: StateFlow<List<Plan>?>

    // Updates run in order. A plan with id 0 is new and gets an id when it's saved.
    fun update(transform: (List<Plan>) -> List<Plan>)
}
