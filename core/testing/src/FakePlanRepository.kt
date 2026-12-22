package org.freetime.core.testing

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import schedule.model.NEW_PLAN_ID
import schedule.model.Plan
import schedule.repository.PlanRepository

class FakePlanRepository(
    plans: List<Plan>? = emptyList(),
) : PlanRepository {
    private val _plans = MutableStateFlow(plans)
    override val plans: StateFlow<List<Plan>?> = _plans

    private var nextId = 1000L

    // New plans get an id when they're saved, like the real repository.
    override fun update(transform: (List<Plan>) -> List<Plan>) {
        _plans.value = transform(_plans.value.orEmpty()).map {
            if (it.id == NEW_PLAN_ID) it.copy(id = nextId++) else it
        }
    }
}
