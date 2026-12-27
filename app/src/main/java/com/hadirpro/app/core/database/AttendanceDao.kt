package com.hadirpro.app.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM pending_attendance ORDER BY timestampEpochMillis DESC")
    fun observeAll(): Flow<List<PendingAttendanceEntity>>

    @Query("SELECT * FROM pending_attendance WHERE syncStatus = 'PENDING'")
    suspend fun getPendingSync(): List<PendingAttendanceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: PendingAttendanceEntity)

    @Query("UPDATE pending_attendance SET syncStatus = :status WHERE clientTransactionId = :id")
    suspend fun updateSyncStatus(id: String, status: String)
}
