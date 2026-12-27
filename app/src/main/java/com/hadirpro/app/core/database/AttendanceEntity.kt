package com.hadirpro.app.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pending_attendance")
data class PendingAttendanceEntity(
    @PrimaryKey val clientTransactionId: String,
    val type: String,
    val timestampEpochMillis: Long,
    val latitude: Double,
    val longitude: Double,
    val photoCachePath: String,
    val verificationMethod: String,
    val syncStatus: String
)
