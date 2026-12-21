package org.freetime.database.routine

import androidx.room3.Entity
import androidx.room3.PrimaryKey

// The routine is a single row. Days of the week are a bitmask, Monday = bit 0.
@Entity(tableName = "routine")
data class RoutineEntity(
    @PrimaryKey val id: Int = ROUTINE_ID,
    val workStart: Int,
    val workEnd: Int,
    val workDays: Int,
    val bedtime: Int,
    val wake: Int,
    val getReady: Int,
    val ideas: String,
    val customIdeas: String,
    val setupDone: Boolean,
) {
    companion object {
        const val ROUTINE_ID = 0
    }
}

@Entity(tableName = "fixed_item")
data class FixedItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val start: Int,
    val duration: Int,
    val days: Int,
)
