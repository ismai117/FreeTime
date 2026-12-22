package org.freetime.testfixtures

import schedule.model.Goal
import schedule.model.readGoal
import schedule.repository.GoalRepository

// Reads goals with the built-in text matching, the same as the app does without the AI model.
class FakeGoalRepository(
    private val answer: (String) -> Goal = ::readGoal,
) : GoalRepository {
    val reads = mutableListOf<String>()

    var prepares = 0
        private set

    override suspend fun read(text: String): Goal {
        reads += text
        return answer(text)
    }

    override suspend fun prepare() {
        prepares++
    }
}
