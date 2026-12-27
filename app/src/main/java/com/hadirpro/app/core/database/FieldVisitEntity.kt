package com.hadirpro.app.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "field_visits")
data class FieldVisitEntity(
    @PrimaryKey val id: String,
    val clientName: String,
    val notes: String,
    val latitude: Double,
    val longitude: Double,
    val visitedAtEpochMillis: Long
)
