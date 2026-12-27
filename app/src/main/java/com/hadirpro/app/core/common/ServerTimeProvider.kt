package com.hadirpro.app.core.common

import android.os.SystemClock
import java.time.Instant
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ServerTimeProvider @Inject constructor() {

    @Volatile
    private var serverEpochAtSync: Long? = null

    @Volatile
    private var elapsedRealtimeAtSync: Long = 0L

    fun syncFromHttpDateHeader(dateHeader: String?) {
        if (dateHeader.isNullOrBlank()) return
        runCatching {
            val serverInstant = Instant.from(DateTimeFormatter.RFC_1123_DATE_TIME.parse(dateHeader))
            serverEpochAtSync = serverInstant.toEpochMilli()
            elapsedRealtimeAtSync = SystemClock.elapsedRealtime()
        }
    }

    fun currentEpochMillis(): Long {
        val baseServer = serverEpochAtSync ?: return System.currentTimeMillis()
        val delta = SystemClock.elapsedRealtime() - elapsedRealtimeAtSync
        return baseServer + delta.coerceAtLeast(0L)
    }
}
