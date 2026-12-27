package com.hadirpro.app.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        PendingAttendanceEntity::class,
        LeaveRequestEntity::class,
        FieldVisitEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class HadirProDatabase : RoomDatabase() {
    abstract fun attendanceDao(): AttendanceDao
    abstract fun leaveRequestDao(): LeaveRequestDao
    abstract fun fieldVisitDao(): FieldVisitDao
}
