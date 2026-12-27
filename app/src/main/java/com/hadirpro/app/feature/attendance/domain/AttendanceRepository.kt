package com.hadirpro.app.feature.attendance.domain

import com.hadirpro.app.core.common.AppResult
import kotlinx.coroutines.flow.Flow

interface AttendanceRepository {
    fun observeDashboard(): Flow<AppResult<HomeDashboardData>>
    suspend fun submitClockAction(
        isClockIn: Boolean,
        latitude: Double,
        longitude: Double,
        photoCachePath: String,
        isOnline: Boolean
    ): AppResult<Unit>
}
