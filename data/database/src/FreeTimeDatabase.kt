package org.freetime.database

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import org.freetime.database.routine.FixedItemEntity
import org.freetime.database.routine.RoutineDao
import org.freetime.database.routine.RoutineEntity
import org.freetime.database.schedule.PlanDao
import org.freetime.database.schedule.PlanEntity

@Database(
    entities = [RoutineEntity::class, FixedItemEntity::class, PlanEntity::class],
    version = 1,
)
@ConstructedBy(FreeTimeDatabaseConstructor::class)
abstract class FreeTimeDatabase : RoomDatabase() {
    abstract fun routineDao(): RoutineDao

    abstract fun planDao(): PlanDao
}

@Suppress("NO_ACTUAL_FOR_EXPECT")
expect object FreeTimeDatabaseConstructor : RoomDatabaseConstructor<FreeTimeDatabase> {
    override fun initialize(): FreeTimeDatabase
}
