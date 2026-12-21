package org.freetime.database.schedule

import androidx.room3.Entity
import androidx.room3.PrimaryKey

// Dates are days since 1970-01-01. Skipped days are a comma-separated list of them.
@Entity(tableName = "plan")
data class PlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val start: Int,
    val duration: Int,
    val weekday: Int?,
    val date: Long,
    val skipped: String,
)
