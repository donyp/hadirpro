package com.hadirpro.app.core.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.hadirpro.app.core.database.AttendanceDao
import com.hadirpro.app.core.network.AttendanceSyncDto
import com.hadirpro.app.core.network.HadirProApiService
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.io.File
import timber.log.Timber

@HiltWorker
class AttendanceSyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val attendanceDao: AttendanceDao,
    private val apiService: HadirProApiService
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val pendingItems = attendanceDao.getPendingSync()
        if (pendingItems.isEmpty()) return Result.success()

        return try {
            pendingItems.forEach { item ->
                apiService.syncAttendance(
                    AttendanceSyncDto(
                        clientTransactionId = item.clientTransactionId,
                        type = item.type,
                        timestampEpochMillis = item.timestampEpochMillis,
                        latitude = item.latitude,
                        longitude = item.longitude,
                        verificationMethod = item.verificationMethod
                    )
                )
                attendanceDao.updateSyncStatus(item.clientTransactionId, "SYNCED")
                if (item.photoCachePath.isNotBlank()) {
                    File(item.photoCachePath).delete()
                }
            }
            Result.success()
        } catch (e: Exception) {
            Timber.w(e, "Sinkronisasi absensi tertunda, menjadwalkan ulang")
            Result.retry()
        }
    }
}
