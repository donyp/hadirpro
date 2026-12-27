package com.hadirpro.app.feature.attendance.data

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.hadirpro.app.core.common.AppResult
import com.hadirpro.app.core.common.ServerTimeProvider
import com.hadirpro.app.core.database.AttendanceDao
import com.hadirpro.app.core.database.PendingAttendanceEntity
import com.hadirpro.app.core.sync.AttendanceSyncWorker
import com.hadirpro.app.feature.attendance.domain.AttendanceRepository
import com.hadirpro.app.feature.attendance.domain.HomeDashboardData
import com.hadirpro.app.feature.attendance.domain.MonthlySummary
import com.hadirpro.app.feature.attendance.domain.TodayAttendance
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.util.UUID
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AttendanceRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val attendanceDao: AttendanceDao,
    private val serverTimeProvider: ServerTimeProvider
) : AttendanceRepository {

    override fun observeDashboard(): Flow<AppResult<HomeDashboardData>> {
        return attendanceDao.observeAll().map { records ->
            val clockInRecord = records.firstOrNull { it.type == "CLOCK_IN" }
            val clockOutRecord = records.firstOrNull { it.type == "CLOCK_OUT" }
            val pendingCount = records.count { it.syncStatus == "PENDING" }

            val clockInTime = clockInRecord?.let {
                Instant.ofEpochMilli(it.timestampEpochMillis)
                    .atZone(ZoneId.systemDefault())
                    .toLocalTime()
            }
            val clockOutTime = clockOutRecord?.let {
                Instant.ofEpochMilli(it.timestampEpochMillis)
                    .atZone(ZoneId.systemDefault())
                    .toLocalTime()
            }

            AppResult.Success(
                HomeDashboardData(
                    employeeName = "Karyawan",
                    department = "Divisi Operasional",
                    todayAttendance = TodayAttendance(
                        clockInTime = clockInTime,
                        clockOutTime = clockOutTime
                    ),
                    monthlySummary = MonthlySummary(
                        presentDays = if (clockInTime != null) 1 else 0
                    ),
                    pendingSyncCount = pendingCount
                )
            )
        }
    }

    override suspend fun submitClockAction(
        isClockIn: Boolean,
        latitude: Double,
        longitude: Double,
        photoCachePath: String,
        isOnline: Boolean
    ): AppResult<Unit> {
        return try {
            val transactionId = UUID.randomUUID().toString()
            val entity = PendingAttendanceEntity(
                clientTransactionId = transactionId,
                type = if (isClockIn) "CLOCK_IN" else "CLOCK_OUT",
                timestampEpochMillis = serverTimeProvider.currentEpochMillis(),
                latitude = latitude,
                longitude = longitude,
                photoCachePath = photoCachePath,
                verificationMethod = if (isOnline) "GPS" else "OFFLINE",
                syncStatus = "PENDING"
            )
            attendanceDao.insert(entity)

            val syncRequest = OneTimeWorkRequestBuilder<AttendanceSyncWorker>()
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                "attendance_sync",
                ExistingWorkPolicy.APPEND_OR_REPLACE,
                syncRequest
            )
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "Gagal menyimpan catatan absensi", e)
        }
    }
}
