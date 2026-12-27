package com.hadirpro.app.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "leave_requests")
data class LeaveRequestEntity(
    @PrimaryKey val id: String,
    val type: String,
    val startDateIso: String,
    val endDateIso: String,
    val reason: String,
    val status: String,
    val createdAtEpochMillis: Long
)
