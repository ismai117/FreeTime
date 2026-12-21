package org.freetime.database.routine

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface RoutineDao {
    @Query("SELECT * FROM routine WHERE id = 0")
    fun observeRoutine(): Flow<RoutineEntity?>

    @Query("SELECT * FROM routine WHERE id = 0")
    suspend fun getRoutine(): RoutineEntity?

    @Query("SELECT * FROM fixed_item ORDER BY id")
    fun observeFixedItems(): Flow<List<FixedItemEntity>>

    @Query("SELECT * FROM fixed_item ORDER BY id")
    suspend fun getFixedItems(): List<FixedItemEntity>

    @Upsert
    suspend fun upsertRoutine(routine: RoutineEntity)

    @Insert
    suspend fun insertFixedItem(item: FixedItemEntity): Long

    @Upsert
    suspend fun upsertFixedItems(items: List<FixedItemEntity>)

    @Query("DELETE FROM fixed_item WHERE id IN (:ids)")
    suspend fun deleteFixedItems(ids: List<Long>)

    @Transaction
    suspend fun save(routine: RoutineEntity, fixedItems: List<FixedItemEntity>) {
        upsertRoutine(routine)
        val kept = fixedItems.map { it.id }.toSet()
        deleteFixedItems(getFixedItems().map { it.id }.filter { it !in kept })
        upsertFixedItems(fixedItems)
    }
}
