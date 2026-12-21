package schedule.repository

import schedule.model.Goal

interface GoalRepository {
    suspend fun read(text: String): Goal

    // Gets ready to read goals, so the first one is quicker.
    suspend fun prepare()
}
