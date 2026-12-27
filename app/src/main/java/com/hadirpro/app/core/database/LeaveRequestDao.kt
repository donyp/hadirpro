package com.hadirpro.app.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LeaveRequestDao {
    @Query("SELECT * FROM leave_requests ORDER BY createdAtEpochMillis DESC")
    fun observeAll(): Flow<List<LeaveRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: LeaveRequestEntity)

    @Query("UPDATE leave_requests SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: String)
}
