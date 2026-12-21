package org.freetime.database.schedule

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PlanDao {
    @Query("SELECT * FROM `plan` ORDER BY date, start")
    fun observeAll(): Flow<List<PlanEntity>>

    @Query("SELECT * FROM `plan` ORDER BY date, start")
    suspend fun getAll(): List<PlanEntity>

    @Upsert
    suspend fun upsert(plans: List<PlanEntity>)

    @Query("DELETE FROM `plan` WHERE id IN (:ids)")
    suspend fun delete(ids: List<Long>)

    @Transaction
    suspend fun replaceAll(plans: List<PlanEntity>) {
        val kept = plans.map { it.id }.toSet()
        delete(getAll().map { it.id }.filter { it !in kept })
        upsert(plans)
    }
}
