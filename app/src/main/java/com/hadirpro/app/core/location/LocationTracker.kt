package com.hadirpro.app.core.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.hadirpro.app.core.security.MockLocationChecker
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

sealed interface LocationSnapshot {
    data class Valid(
        val latitude: Double,
        val longitude: Double,
        val accuracyMeters: Float
    ) : LocationSnapshot

    data object MockDetected : LocationSnapshot
    data object PermissionDenied : LocationSnapshot
    data class Unavailable(val reason: String) : LocationSnapshot
}

interface LocationTracker {
    suspend fun getCurrentLocation(): LocationSnapshot
}

@Singleton
class FusedLocationTracker @Inject constructor(
    @ApplicationContext private val context: Context,
    private val mockLocationChecker: MockLocationChecker
) : LocationTracker {

    private val client by lazy {
        LocationServices.getFusedLocationProviderClient(context)
    }

    @SuppressLint("MissingPermission")
    override suspend fun getCurrentLocation(): LocationSnapshot {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasFine && !hasCoarse) {
            return LocationSnapshot.PermissionDenied
        }

        return suspendCancellableCoroutine { continuation ->
            val cts = CancellationTokenSource()
            continuation.invokeOnCancellation { cts.cancel() }

            client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token)
                .addOnSuccessListener { location ->
                    if (!continuation.isActive) return@addOnSuccessListener
                    if (location == null) {
                        continuation.resume(LocationSnapshot.Unavailable("Lokasi GPS belum tersedia"))
                    } else if (mockLocationChecker.isMockLocation(location)) {
                        continuation.resume(LocationSnapshot.MockDetected)
                    } else {
                        continuation.resume(
                            LocationSnapshot.Valid(
                                latitude = location.latitude,
                                longitude = location.longitude,
                                accuracyMeters = location.accuracy
                            )
                        )
                    }
                }
                .addOnFailureListener { error ->
                    if (!continuation.isActive) return@addOnFailureListener
                    continuation.resume(
                        LocationSnapshot.Unavailable(error.message ?: "Gagal membaca lokasi")
                    )
                }
        }
    }
}
