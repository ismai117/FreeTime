package org.freetime.database

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import di.PlatformContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.freetime.database.routine.RoutineDao
import org.freetime.database.schedule.PlanDao

@ContributesTo(AppScope::class)
@BindingContainer
object DatabaseGraph {
    @Provides
    @SingleIn(AppScope::class)
    fun provideDatabase(platformContext: PlatformContext): FreeTimeDatabase =
        Room.databaseBuilder<FreeTimeDatabase>(name = databasePath(platformContext))
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()

    @Provides
    fun provideRoutineDao(database: FreeTimeDatabase): RoutineDao = database.routineDao()

    @Provides
    fun providePlanDao(database: FreeTimeDatabase): PlanDao = database.planDao()
}
