package com.hadirpro.app.feature.attendance.domain

import java.time.LocalTime

enum class WorkMode {
    WFO,
    WFH,
    FIELD
}

enum class GeofenceStatus {
    IN_RADIUS,
    OUT_OF_RADIUS,
    OFFLINE,
    MOCK_DETECTED
}

data class TodayAttendance(
    val clockInTime: LocalTime? = null,
    val clockOutTime: LocalTime? = null,
    val workMode: WorkMode = WorkMode.WFO,
    val shiftLabel: String = "08:00 - 17:00"
)

data class MonthlySummary(
    val presentDays: Int = 0,
    val lateCount: Int = 0,
    val lateMinutes: Int = 0,
    val remainingLeaveDays: Int = 0,
    val overtimeHours: Double = 0.0
)

data class HomeDashboardData(
    val employeeName: String,
    val department: String,
    val todayAttendance: TodayAttendance,
    val monthlySummary: MonthlySummary,
    val pendingSyncCount: Int = 0
)
