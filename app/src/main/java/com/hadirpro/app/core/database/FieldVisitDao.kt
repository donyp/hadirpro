package com.hadirpro.app.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FieldVisitDao {
    @Query("SELECT * FROM field_visits ORDER BY visitedAtEpochMillis DESC")
    fun observeAll(): Flow<List<FieldVisitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: FieldVisitEntity)
}
